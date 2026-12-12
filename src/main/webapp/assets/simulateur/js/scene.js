import * as THREE from '../lib/three.module.js';
import { GLTFLoader } from '../lib/GLTFLoader.js';
import { OrbitControls } from '../lib/OrbitControls.js';
import { createRoadLoop } from './road-network.js?v=2';
import { createVehicle } from './vehicles.js?v=2';

/** Model viewer with one car following the map's grey road loop. */
export async function createScene(container) {
    const scene = new THREE.Scene();
    scene.background = new THREE.Color('#c6d5de');

    const camera = new THREE.PerspectiveCamera(45, 1, 0.01, 1000);
    const renderer = new THREE.WebGLRenderer({ antialias: true });
    renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
    renderer.outputColorSpace = THREE.SRGBColorSpace;
    container.appendChild(renderer.domElement);

    const controls = new OrbitControls(camera, renderer.domElement);
    controls.maxPolarAngle = Math.PI / 2 - 0.02;
    scene.add(new THREE.HemisphereLight(0xffffff, 0x67705e, 2.5));
    const sun = new THREE.DirectionalLight(0xffffff, 3);
    sun.position.set(10, 20, 10);
    scene.add(sun);

    // Resolve relative to this module, including the deployed application's context path.
    const loader = new GLTFLoader();
    const models = await Promise.allSettled([
        loader.loadAsync(new URL('../models/map.glb', import.meta.url).href),
        loader.loadAsync(new URL('../models/car.glb', import.meta.url).href),
    ]);
    if (models.some(result => result.status === 'rejected')) {
        for (const result of models) {
            if (result.status === 'fulfilled') disposeModel(result.value.scene);
        }
        controls.dispose();
        renderer.dispose();
        renderer.domElement.remove();
        throw new Error('Un modèle GLB est indisponible ou invalide.');
    }
    const map = models[0].value.scene;
    const car = models[1].value.scene;

    // Center the map without changing the exported proportions.
    const mapBounds = new THREE.Box3().setFromObject(map);
    const mapCenter = mapBounds.getCenter(new THREE.Vector3());
    map.position.sub(new THREE.Vector3(mapCenter.x, mapBounds.min.y, mapCenter.z));
    scene.add(map);
    mapBounds.setFromObject(map);
    const mapSize = mapBounds.getSize(new THREE.Vector3());
    const span = Math.max(mapSize.x, mapSize.z, 1);

    const vehicle = createVehicle(car, createRoadLoop(map));
    scene.add(vehicle.object);

    const bounds = new THREE.Box3().setFromObject(map).expandByObject(vehicle.object);
    const center = bounds.getCenter(new THREE.Vector3());
    const radius = bounds.getBoundingSphere(new THREE.Sphere()).radius;
    controls.target.copy(center);
    controls.minDistance = span * 0.08;
    controls.maxDistance = span * 6;
    camera.near = span / 1000;
    camera.far = span * 100;

    let initialView = true;
    function render() { renderer.render(scene, camera); }
    const observer = new ResizeObserver(() => {
        const width = container.clientWidth;
        const height = container.clientHeight;
        if (!width || !height) return;
        renderer.setSize(width, height, false);
        camera.aspect = width / height;
        camera.updateProjectionMatrix();
        if (initialView) {
            const halfFov = Math.atan(Math.tan(THREE.MathUtils.degToRad(camera.fov / 2)) * Math.min(camera.aspect, 1));
            const distance = radius / Math.sin(halfFov) * 1.15;
            camera.position.copy(center).add(new THREE.Vector3(1, 1.2, 1).normalize().multiplyScalar(distance));
            controls.update();
            initialView = false;
        }
        render();
    });
    controls.addEventListener('change', render);
    observer.observe(container);

    let previousTime;
    renderer.setAnimationLoop(time => {
        // Clamp elapsed time so returning to a background tab cannot teleport the car.
        const delta = previousTime === undefined ? 0 : Math.min((time - previousTime) / 1000, 0.05);
        previousTime = time;
        vehicle.update(delta);
        render();
    });

    window.addEventListener('pagehide', event => {
        if (event.persisted) return;
        renderer.setAnimationLoop(null);
        observer.disconnect();
        controls.dispose();
        disposeModel(map);
        disposeModel(car);
        renderer.dispose();
    });
}

function disposeModel(model) {
    model.traverse(object => {
        object.geometry?.dispose();
        const materials = Array.isArray(object.material) ? object.material : [object.material];
        for (const material of materials) {
            if (!material) continue;
            for (const value of Object.values(material)) {
                if (value?.isTexture) value.dispose();
            }
            material.dispose();
        }
    });
}
