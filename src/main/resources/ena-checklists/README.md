# ENA sample checklists

Machine-readable ENA checklists from
[ELIXIR-Belgium/ENA-metadata-templates](https://github.com/ELIXIR-Belgium/ENA-metadata-templates) (MIT, see
`LICENSE`), commit `567a3e5efc06e6b5133cab62b2e09f260cef410d`. That repository regenerates them from ENA every week.

To update a checklist or add one, copy `templates/<id>/<id>.json` from there and list the ID in `EnaChecklistCatalog`.
The files keep only one unit per field, while ENA may allow several (e.g. `host age`).
