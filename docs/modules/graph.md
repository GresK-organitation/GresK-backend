# Dependencias entre módulos

Generado por `ModulithTest`: no lo edites a mano. Una flecha continua es una llamada a la `api`; una discontinua, un evento que se escucha.
`shared` no aparece: lo usan todos.

## Por capas

Cada módulo solo usa módulos de capas anteriores, así que no hay ciclos.

| Capa | Módulos |
|---|---|
| 0 | `account`, `supplier`, `trends`, `venue` |
| 1 | `promoter` |
| 2 | `artist` |
| 3 | `booking`, `event` |
| 4 | `agenda`, `logistics`, `setlist`, `show`, `ticket`, `user` |
| 5 | `email`, `passport`, `social`, `tastemaker` |
| 6 | `journal`, `review`, `rider` |
| 7 | `contract`, `curation`, `discovery`, `musicdna`, `quotation` |
| 8 | `finance` |
| 9 | `expense`, `overview` |

## Grafo

```mermaid
flowchart BT
    account
    agenda
    artist
    booking
    contract
    curation
    discovery
    email
    event
    expense
    finance
    journal
    logistics
    musicdna
    overview
    passport
    promoter
    quotation
    review
    rider
    setlist
    show
    social
    supplier
    tastemaker
    ticket
    trends
    user
    venue
    agenda --> event
    agenda --> promoter
    artist --> promoter
    booking --> artist
    contract --> agenda
    contract --> artist
    contract --> email
    contract --> event
    contract --> rider
    contract --> show
    curation --> journal
    curation --> review
    curation --> social
    discovery --> artist
    discovery --> event
    discovery --> review
    discovery --> user
    email --> event
    email --> show
    event --> artist
    event --> promoter
    event --> venue
    expense --> contract
    expense --> email
    expense --> event
    expense --> finance
    expense --> show
    expense --> ticket
    finance --> contract
    finance --> event
    finance --> ticket
    journal --> artist
    journal --> event
    journal --> social
    journal --> user
    logistics --> artist
    logistics --> booking
    musicdna --> event
    musicdna -.-> journal
    musicdna -.-> review
    musicdna --> social
    musicdna --> ticket
    musicdna --> user
    overview --> agenda
    overview --> artist
    overview --> contract
    overview --> email
    overview --> event
    overview --> finance
    overview --> rider
    overview --> show
    overview --> ticket
    passport --> event
    passport -.-> ticket
    promoter -.-> account
    quotation --> event
    quotation --> rider
    quotation --> supplier
    review --> artist
    review --> event
    review --> social
    review --> ticket
    review --> user
    rider --> artist
    rider --> email
    rider --> event
    setlist --> event
    show --> event
    show --> venue
    social --> user
    tastemaker --> account
    tastemaker --> artist
    tastemaker --> event
    tastemaker --> promoter
    tastemaker -.-> ticket
    ticket -.-> event
    user -.-> account
    user --> artist
    user --> event
```

## Módulo a módulo

| Módulo | Usa | Lo usan |
|---|---|---|
| `account` | — | `promoter`, `tastemaker`, `user` |
| `agenda` | `event`, `promoter` | `contract`, `overview` |
| `artist` | `promoter` | `booking`, `contract`, `discovery`, `event`, `journal`, `logistics`, `overview`, `review`, `rider`, `tastemaker`, `user` |
| `booking` | `artist` | `logistics` |
| `contract` | `agenda`, `artist`, `email`, `event`, `rider`, `show` | `expense`, `finance`, `overview` |
| `curation` | `journal`, `review`, `social` | — |
| `discovery` | `artist`, `event`, `review`, `user` | — |
| `email` | `event`, `show` | `contract`, `expense`, `overview`, `rider` |
| `event` | `artist`, `promoter`, `venue` | `agenda`, `contract`, `discovery`, `email`, `expense`, `finance`, `journal`, `musicdna`, `overview`, `passport`, `quotation`, `review`, `rider`, `setlist`, `show`, `tastemaker`, `ticket`, `user` |
| `expense` | `contract`, `email`, `event`, `finance`, `show`, `ticket` | — |
| `finance` | `contract`, `event`, `ticket` | `expense`, `overview` |
| `journal` | `artist`, `event`, `social`, `user` | `curation`, `musicdna` |
| `logistics` | `artist`, `booking` | — |
| `musicdna` | `event`, `journal`, `review`, `social`, `ticket`, `user` | — |
| `overview` | `agenda`, `artist`, `contract`, `email`, `event`, `finance`, `rider`, `show`, `ticket` | — |
| `passport` | `event`, `ticket` | — |
| `promoter` | `account` | `agenda`, `artist`, `event`, `tastemaker` |
| `quotation` | `event`, `rider`, `supplier` | — |
| `review` | `artist`, `event`, `social`, `ticket`, `user` | `curation`, `discovery`, `musicdna` |
| `rider` | `artist`, `email`, `event` | `contract`, `overview`, `quotation` |
| `setlist` | `event` | — |
| `show` | `event`, `venue` | `contract`, `email`, `expense`, `overview` |
| `social` | `user` | `curation`, `journal`, `musicdna`, `review` |
| `supplier` | — | `quotation` |
| `tastemaker` | `account`, `artist`, `event`, `promoter`, `ticket` | — |
| `ticket` | `event` | `expense`, `finance`, `musicdna`, `overview`, `passport`, `review`, `tastemaker` |
| `trends` | — | — |
| `user` | `account`, `artist`, `event` | `discovery`, `journal`, `musicdna`, `review`, `social` |
| `venue` | — | `event`, `show` |
