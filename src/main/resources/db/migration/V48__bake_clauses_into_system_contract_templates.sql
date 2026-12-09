-- V33 dejó un comentario "las cláusulas se anexan aparte" en el cuerpo de las 4
-- plantillas de sistema, pero nada en el código llegaba a insertarlas de verdad ahí
-- (defaultClauseTemplateIds nunca se consume en el pipeline de renderizado). Esta
-- migración corrige eso incrustando el texto real de las cláusulas de V31 directamente
-- en el body_markdown, para que la plantilla de partida sea un contrato completo y
-- editable desde el primer momento — sin ningún paso de "merge" oculto.

UPDATE contract_templates SET body_markdown =
$md$# CONTRATO DE ACTUACIÓN EN DIRECTO

**Referencia:** {{contract.referenceNumber}}
**Lugar y fecha de firma:** {{contract.contractCity}}, {{contract.contractDate}}

## Partes contratantes

**Parte A (Promotor):** {{partyA.name}}, con NIF/CIF {{partyA.taxId}}, domicilio en {{partyA.address}} ({{partyA.country}}), representada por {{partyA.signatoryName}} ({{partyA.signatoryRole}}).

**Parte B (Artista):** {{partyB.name}}, con NIF/CIF {{partyB.taxId}}, domicilio en {{partyB.address}} ({{partyB.country}}), representada por {{partyB.signatoryName}} ({{partyB.signatoryRole}}).

## Objeto

Las partes acuerdan la realización de una actuación en directo del artista **{{artist.name}}** en el evento **{{event.title}}**, celebrado en {{event.venue}} el {{event.eventDate}}, con un aforo total de {{event.capacityTotal}} personas.

## Detalles de la actuación

- Recinto: {{performance.venue}}
- Fecha: {{performance.eventDate}}
- Horario: {{performance.showTime}}
- Duración aproximada: {{performance.durationMinutes}} minutos

## Condiciones económicas

El caché pactado asciende a **{{financial.feeAmount}} {{financial.feeCurrency}}**.

Retención fiscal aplicable: {{financial.withholdingTax.type}} ({{financial.withholdingTax.ratePercentage}}%). Importe retenido: {{financial.withholdingTax.withheldAmount}} {{financial.feeCurrency}}.

## Cláusulas

**1. Objeto del contrato**
Las partes contratantes acuerdan mediante el presente contrato la realización de una actuación en directo en las condiciones que a continuación se detallan.

**2. Fecha, lugar y duración**
La actuación tendrá lugar en el recinto y fecha indicados en el apartado de detalles de la actuación. La duración aproximada del show será la especificada, sin incluir el tiempo de prueba de sonido.

**3. Honorarios**
El importe pactado por la actuación es el reflejado en el apartado de condiciones económicas del presente contrato, expresado en la moneda indicada.

**4. Forma de pago**
Los pagos se realizarán de acuerdo con el calendario de pagos especificado en el apartado económico. Todos los importes son netos, libres de comisiones bancarias.

**5. Condiciones técnicas**
El promotor se compromete a facilitar los medios técnicos descritos en el rider técnico del artista, o equivalentes aprobados expresamente por el artista. El promotor asumirá los costes de producción técnica salvo pacto en contrario.

**6. Cancelación por el artista**
En caso de cancelación por parte del artista con menos de 30 días de antelación a la fecha del evento, el artista deberá devolver las cantidades ya percibidas y podrá ser objeto de una penalización del 20% del total del caché pactado.

**7. Cancelación por el promotor**
En caso de cancelación por parte del promotor con menos de 30 días de antelación, el promotor abonará al artista el 50% del total del caché pactado como indemnización, sin perjuicio de las cantidades ya entregadas.

**8. Jurisdicción y ley aplicable**
Para cualquier controversia derivada del presente contrato, las partes se someten expresamente a la jurisdicción y competencia de los Juzgados y Tribunales indicados en el apartado de jurisdicción, con renuncia a cualquier otro fuero.

## Firmas

En {{contract.contractCity}}, a {{contract.contractDate}}. Jurisdicción: {{contract.jurisdiction}}.

---

**PARTE A** — {{partyA.signatoryName}}, {{partyA.signatoryRole}}
Firma: _______________________

**PARTE B** — {{partyB.signatoryName}}, {{partyB.signatoryRole}}
Firma: _______________________
$md$
WHERE id = '00000000-0000-0000-0011-000000000001';

UPDATE contract_templates SET body_markdown =
$md$# CONTRATO DE REPRESENTACIÓN ARTÍSTICA

**Referencia:** {{contract.referenceNumber}}
**Lugar y fecha de firma:** {{contract.contractCity}}, {{contract.contractDate}}

## Partes contratantes

**Parte A (Agencia):** {{partyA.name}}, con NIF/CIF {{partyA.taxId}}, domicilio en {{partyA.address}} ({{partyA.country}}), representada por {{partyA.signatoryName}} ({{partyA.signatoryRole}}).

**Parte B (Artista):** {{partyB.name}}, con NIF/CIF {{partyB.taxId}}, domicilio en {{partyB.address}} ({{partyB.country}}), representada por {{partyB.signatoryName}} ({{partyB.signatoryRole}}).

## Objeto

La agencia asume la representación artística de **{{artist.name}}** para la gestión, negociación y contratación de actuaciones durante la vigencia del presente contrato.

## Condiciones económicas

Comisión de representación pactada sobre el importe bruto de cada contrato de actuación conseguido: ver apartado económico ({{financial.feeAmount}} {{financial.feeCurrency}} de referencia).

## Cláusulas

**1. Objeto**
La agencia de representación asume la representación artística del artista para la gestión, negociación y contratación de actuaciones en el territorio pactado y durante el periodo de vigencia del presente contrato.

**2. Duración**
El presente contrato entrará en vigor en la fecha de su firma y tendrá una duración de doce (12) meses, renovándose tácitamente por periodos iguales salvo denuncia de cualquiera de las partes con 30 días de antelación.

**3. Comisión de representación**
La agencia percibirá una comisión del quince por ciento (15%) sobre el importe bruto de todos los contratos de actuación conseguidos durante la vigencia de este acuerdo, incluidas las renovaciones y los contratos firmados durante los seis meses posteriores a la extinción.

**4. Obligaciones de la agencia**
La agencia se compromete a: (a) gestionar activamente la agenda de actuaciones del artista; (b) negociar en las mejores condiciones posibles; (c) rendir cuentas detalladas mensualmente; (d) actuar siempre en interés del artista.

**5. Obligaciones del artista**
El artista se compromete a: (a) canalizar toda negociación a través de la agencia; (b) comunicar con antelación suficiente cualquier compromiso previo; (c) mantener vigente su disponibilidad técnica y rider; (d) no establecer acuerdos de representación paralelos en el territorio cubierto.

**6. Resolución del contrato**
El contrato podrá resolverse anticipadamente por incumplimiento grave de cualquiera de las partes, previa comunicación escrita con 15 días de antelación. La resolución no afectará a los derechos de comisión devengados sobre contratos ya firmados.

## Firmas

En {{contract.contractCity}}, a {{contract.contractDate}}. Jurisdicción: {{contract.jurisdiction}}.

---

**PARTE A** — {{partyA.signatoryName}}, {{partyA.signatoryRole}}
Firma: _______________________

**PARTE B** — {{partyB.signatoryName}}, {{partyB.signatoryRole}}
Firma: _______________________
$md$
WHERE id = '00000000-0000-0000-0011-000000000002';

UPDATE contract_templates SET body_markdown =
$md$# CONTRATO DE VENTA DE ENTRADAS

**Referencia:** {{contract.referenceNumber}}
**Lugar y fecha de firma:** {{contract.contractCity}}, {{contract.contractDate}}

## Partes contratantes

**Parte A (Promotor):** {{partyA.name}}, con NIF/CIF {{partyA.taxId}}, domicilio en {{partyA.address}} ({{partyA.country}}).

**Parte B (Ticketera/Empresa):** {{partyB.name}}, con NIF/CIF {{partyB.taxId}}, domicilio en {{partyB.address}} ({{partyB.country}}).

## Objeto

El presente contrato regula la venta de entradas para el evento **{{event.title}}**, celebrado en {{event.venue}} el {{event.eventDate}}, con un aforo total de {{event.capacityTotal}} entradas a un precio de {{event.priceAmount}} {{event.priceCurrency}}.

## Condiciones económicas

Ingresos netos a distribuir entre las partes según los porcentajes especificados en el apartado económico. Importe de referencia: {{financial.feeAmount}} {{financial.feeCurrency}}.

## Cláusulas

**1. Objeto**
El presente contrato regula las condiciones de venta de entradas para el evento detallado, así como la distribución de los ingresos generados entre las partes.

**2. Distribución de ingresos**
Los ingresos netos por venta de entradas, deducidos los gastos de plataforma y gestión acordados, se distribuirán entre las partes en los porcentajes especificados en el apartado económico.

**3. Responsabilidad sobre el aforo**
El promotor es responsable de garantizar que la venta de entradas no supere la capacidad legal del recinto. La plataforma de venta informará en tiempo real del estado del aforo disponible.

**4. Liquidación final**
La liquidación final de los ingresos por venta de entradas se realizará en un plazo máximo de diez (10) días hábiles tras la celebración del evento, previa presentación del justificante de realización del mismo.

**5. Devoluciones y cancelaciones**
En caso de cancelación o aplazamiento del evento por causas imputables al promotor, se procederá al reembolso íntegro de las entradas vendidas. Los costes de gestión de devolución correrán a cargo del promotor.

## Firmas

En {{contract.contractCity}}, a {{contract.contractDate}}. Jurisdicción: {{contract.jurisdiction}}.

---

**PARTE A** — {{partyA.signatoryName}}, {{partyA.signatoryRole}}
Firma: _______________________

**PARTE B** — {{partyB.signatoryName}}, {{partyB.signatoryRole}}
Firma: _______________________
$md$
WHERE id = '00000000-0000-0000-0011-000000000003';

UPDATE contract_templates SET body_markdown =
$md$# CONTRATO DE EVENTO PRIVADO

**Referencia:** {{contract.referenceNumber}}
**Lugar y fecha de firma:** {{contract.contractCity}}, {{contract.contractDate}}

## Partes contratantes

**Parte A (Contratante):** {{partyA.name}}, con NIF/CIF {{partyA.taxId}}, domicilio en {{partyA.address}} ({{partyA.country}}).

**Parte B (Promotor/Artista):** {{partyB.name}}, con NIF/CIF {{partyB.taxId}}, domicilio en {{partyB.address}} ({{partyB.country}}).

## Objeto

El presente contrato regula la organización y producción de un evento privado con la actuación de **{{artist.name}}**, celebrado en {{performance.venue}} el {{performance.eventDate}}.

## Detalles de la actuación

- Recinto: {{performance.venue}}
- Fecha: {{performance.eventDate}}
- Horario: {{performance.showTime}}
- Duración aproximada: {{performance.durationMinutes}} minutos

## Condiciones económicas

Honorarios globales pactados: **{{financial.feeAmount}} {{financial.feeCurrency}}**.

## Cláusulas

**1. Objeto del contrato**
El presente contrato regula la organización y producción de un evento privado de entretenimiento en las condiciones económicas, técnicas y artísticas que se detallan a continuación.

**2. Actuaciones y programación**
El promotor/artista se compromete a la realización de las actuaciones artísticas detalladas, con el equipo y la duración especificados. Cualquier modificación en el cartel deberá ser acordada por ambas partes con 15 días de antelación.

**3. Condiciones del recinto**
El contratante facilitará el espacio adecuado para la celebración del evento, incluyendo el acceso con suficiente antelación para el montaje, la infraestructura eléctrica requerida y los elementos de seguridad exigibles por la normativa vigente.

**4. Honorarios globales**
El importe total pactado por la producción artística del evento es el indicado en el apartado económico. Este importe incluye todos los costes artísticos, sin perjuicio de los gastos de producción técnica que se detallan en el rider.

**5. Logística y producción técnica**
El promotor/contratante asumirá los gastos de alojamiento, manutención y desplazamiento del equipo artístico según las condiciones del rider. Los gastos técnicos de producción (sonido, iluminación, escenario) correrán por cuenta de la parte indicada en el apartado económico.

**6. Cancelación y fuerza mayor**
Ambas partes quedan exoneradas de responsabilidad en caso de fuerza mayor debidamente acreditada (causas meteorológicas extremas, decisiones gubernamentales, emergencias sanitarias, etc.). En tal caso se procederá a la devolución de los importes ya abonados, deducidos los gastos irrecuperables acreditados.

**7. Confidencialidad**
Ambas partes se comprometen a mantener en estricta confidencialidad todos los términos económicos del presente contrato, así como cualquier información sensible sobre el evento privado y sus asistentes, durante la vigencia del contrato y durante los dos años siguientes a su extinción.

## Firmas

En {{contract.contractCity}}, a {{contract.contractDate}}. Jurisdicción: {{contract.jurisdiction}}.

---

**PARTE A** — {{partyA.signatoryName}}, {{partyA.signatoryRole}}
Firma: _______________________

**PARTE B** — {{partyB.signatoryName}}, {{partyB.signatoryRole}}
Firma: _______________________
$md$
WHERE id = '00000000-0000-0000-0011-000000000004';
