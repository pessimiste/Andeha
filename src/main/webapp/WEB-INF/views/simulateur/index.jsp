<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Simulateur 3D — Andeha</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/simulateur/css/simulateur.css?v=2">
</head>
<body>
    <main>
        <section aria-label="Vue 3D" class="viewer">
            <div id="scene" aria-label="Carte et voiture en 3D"></div>
            <p id="scene-status" role="status" aria-live="polite">Chargement des modèles…</p>
        </section>
    </main>
    <script type="module" src="${pageContext.request.contextPath}/assets/simulateur/js/main.js?v=2"></script>
</body>
</html>
