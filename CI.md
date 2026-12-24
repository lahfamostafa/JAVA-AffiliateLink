kanlanciw new version ghi l 10% diyal l'users , b7al instagram ??

- CI/CD :: le code a gauche , users a droite , et tous les chose au milieurs ont un seul objectif : reduire le risque , et incrementer la vitesse.

  ->Build : compiler la version (npm, pip, maven)

  ->Test : les tester (Junit, pytest)

  ->Analyse : SonarQube


|=> CI c'est pas pour les deploiments , c'est pour capter les problemes rapidement 



| Composant | Rôle |
|---|---|
| **Controller** | Organise et supervise les tâches. |
| **Agent** | Exécute les tâches demandées par le contrôleur. |
| **Job** | Travail automatisé configuré dans Jenkins. |
| **Build** | Une exécution particulière d'un job. |
| **Plugin** | Extension qui ajoute des fonctionnalités. |
| **Workspace** | Répertoire de travail utilisé pour exécuter le projet. |




Questions possibles du formateur 🎯


1. Quelle est la différence entre Jenkins et Docker ?

Jenkins automatise les tâches, tandis que Docker permet de construire et d'exécuter des applications dans des conteneurs.


2. Quelle est la différence entre un job et un build ?

Un job représente une tâche configurée. Un build représente une exécution de cette tâche.


3. Pourquoi utiliser un Jenkinsfile ?

Pour définir, partager et versionner le pipeline avec le code source.


4. Que se passe-t-il si un test échoue ?

Par défaut, si la commande de test retourne une erreur non interceptée, le pipeline échoue et les stages suivants sont ignorés.


5. Quelle est la différence entre agent any et agent none ?

- agent any autorise l'exécution sur n'importe quel agent disponible et éligible.
- agent none évite d'attribuer un agent global. Les stages qui nécessitent un agent doivent alors le déclarer.


6. Pourquoi utiliser post always pour les rapports ?

Pour récupérer les résultats des tests même en cas d'échec.


7. Quelle est la différence entre cron et pollSCM ?

cron lance le pipeline selon un planning. pollSCM vérifie périodiquement les modifications et déclenche un build lorsqu'un changement pertinent est détecté.


8. Pourquoi utiliser un volume Docker ?

Pour conserver les données et configurations Jenkins après la suppression du conteneur.


9. Pourquoi utiliser un Multibranch Pipeline ?

Pour découvrir et gérer automatiquement les pipelines des différentes branches du dépôt.


10. Est-ce que Jenkins peut fonctionner sans Docker ?

Oui. Jenkins peut être installé directement sur une machine disposant d'une version compatible de Java.


11. Pourquoi ne pas mettre les secrets dans le Jenkinsfile ?

Parce que le fichier est versionné dans Git et que les secrets peuvent rester accessibles dans l'historique.


12. Est-ce que publier une image Docker signifie faire du Continuous Deployment ?

Non. Le Continuous Deployment implique une mise en production automatique.


13. Quelle est la différence entre un Jenkinsfile et un Dockerfile ?

| Jenkinsfile | Dockerfile |
|---|---|
| Définit le pipeline CI/CD. | Définit la construction d'une image Docker. |
| Interprété par Jenkins. | Utilisé par Docker. |
| Automatise les étapes. | Décrit l'environnement et l'application. |