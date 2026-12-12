import { createScene } from './scene.js?v=2';

const container = document.querySelector('#scene');
const status = document.querySelector('#scene-status');

try {
    await createScene(container);
    status.hidden = true;
} catch (error) {
    console.error('Chargement de la vue 3D impossible.', error);
    status.dataset.error = '';
    status.textContent = 'Impossible d’afficher la scène 3D. Vérifie la disponibilité des modèles et la prise en charge de WebGL, puis recharge la page.';
}
