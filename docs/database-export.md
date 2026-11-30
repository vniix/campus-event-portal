# Database file for submission (Owner: Lana Qassem)
After the final version works, export the database for Blackboard:

    mysqldump -u root -p event_portal > docs/event_portal.sql

or MySQL Workbench → Server → Data Export → event_portal → "Export to Self-Contained File".
Commit `docs/event_portal.sql` and also add the ER diagram image here (`docs/er-diagram.png`).
