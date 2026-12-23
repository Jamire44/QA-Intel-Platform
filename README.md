# QA-Intel-Platform

Test Database Docker Command:

    docker exec -it qip-rebuild-db psql -U qip_dev -d qip_dev -c 'CREATE DATABASE qip_test;'

# Roadmap

## Phase 1

* PostgreSQL infra and schema setup ✔
* SyncJob Lifecycle ✔
* SyncAttempt LifeCycle ✔
* Historical cursor retrieval ✔
* Unit Testing for the previous milestones ✔
* Team and Project entities ✔
* Sync flow
* Jira integration
* Testrail integration
* Azure integration
* Assessment Creation
* Scoring Creation
* React setup