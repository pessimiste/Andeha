import * as THREE from '../lib/three.module.js';

// Center of the grey loop around the central green island, in map.glb coordinates.
// Keep these points tied to the Blender model, rather than its bounding rectangle.
const LOOP = [
    [-0.647, 0.006], [-0.585, 0.119], [-0.556, 0.200], [-0.519, 0.250],
    [-0.485, 0.280], [-0.430, 0.297], [-0.365, 0.276],
    [-0.316, 0.235], [-0.251, 0.184], [-0.187, 0.116],
    [-0.136, 0.055], [-0.110, 0.000], [-0.128, -0.064],
    [-0.164, -0.119], [-0.200, -0.140], [-0.280, -0.141],
    [-0.345, -0.157], [-0.397, -0.203], [-0.447, -0.250],
    [-0.510, -0.244], [-0.570, -0.230], [-0.612, -0.185],
    [-0.643, -0.112], [-0.652, -0.054],
];

export function createRoadLoop(map) {
    map.updateWorldMatrix(true, true);
    const mesh = map.getObjectByName('Plane');
    if (!mesh) throw new Error('Le réseau prévu pour map.glb est introuvable.');
    const points = LOOP.map(([x, z]) => mesh.localToWorld(new THREE.Vector3(x, 0.0015502842143177986, z)));
    return new THREE.CatmullRomCurve3(points, true, 'centripetal');
}
