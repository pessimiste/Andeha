import * as THREE from '../lib/three.module.js';

/** Move the supplied model at constant speed, preserving its exported scale. */
export function createVehicle(car, path) {
    const vehicle = new THREE.Group();
    const bounds = new THREE.Box3().setFromObject(car);
    const center = bounds.getCenter(new THREE.Vector3());
    car.position.add(new THREE.Vector3(-center.x, -bounds.min.y + 0.001, -center.z));
    vehicle.add(car);

    const length = path.getLength();
    const speed = 0.35; // Map units per second; visual demonstration only.
    const exportedYaw = 0.458524245; // Forward axis of the supplied Blender car: +X.
    let distance = 0;
    function update(deltaSeconds) {
        distance = (distance + speed * deltaSeconds) % length;
        const progress = distance / length;
        vehicle.position.copy(path.getPointAt(progress));
        const tangent = path.getTangentAt(progress);
        vehicle.rotation.y = Math.atan2(-tangent.z, tangent.x) - exportedYaw;
    }
    update(0);
    return { object: vehicle, update };
}
