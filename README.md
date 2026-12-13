# FarmaciaApp
Farmacia Nube Celestial Huaxia

Nombre y descripción:
Farmacia Nube Celestial Huaxia, en Santiago Centro. Vende hierbas medicinales milenarias
a granel , pildoras espirituales y de uso externo. todo importado de la República Popular
China . Hoy el dueño maneja el inventario en cuadernos con nombres en chino, pero sus
empleados son venezolanos y chilenos,lo que provoca que la barrera del idioma entre el
dueño y sus trabajadores causen problemas en la organización del negocio; productos
duplicados, precios mal calculados por peso y pérdida de control sobre lo que está en
aduana. Necesita una aplicación de escritorio para registrar su catálogo, seguir el estado de
cada producto y calcular su precio final de venta.
Elemento principal, datos comunes y tipos 

(C1):
Producto, con nombre (3 a 40 caracteres), pureza (1 % a 100 %), precio base (más de $0 y
hasta $500.000), stock (0 a 999) y fecha de caducidad (posterior a la fecha actual).
● Hierba espiritual: elemento (fuego, agua, madera, metal o tierra) y edad (100 a
10.000 años).
● Píldora o elixir: grado (1 a 9) y reino mínimo requerido (Refinamiento de Qi,
Establecimiento de Fundación, Núcleo Dorado o Alma Naciente).
● Tesoro de uso externo: tipo (aceite, ungüento o bálsamo) y bestia de origen
(dragón, fénix, tortuga negra, tigre blanco o qilin).
Valor calculado y regla de cálculo 

(C2):
Precio final de venta en pesos chilenos.
● Hierba espiritual: precio base × (edad / 100).
● Píldora o elixir: precio base × grado, más 30 % si requiere Núcleo Dorado o un reino
superior.
● Tesoro de uso externo: precio base, más 100 % si la bestia de origen es dragón o
fénix.
Comportamiento común y tipos que lo comparten 

(C3):
Interfaz: interno o externo, interno implementa Hierba Espiritual y píldora o elixir y externo
implementa los tesoros de uso externo. Sus métodos son getQiOtorgado() y
tieneRiesgoDesviacionQi(reinodelcultivador). este último verifica y devuelve verdadero si el
cultivador está bajo el reino mínimo requerido.
w
Entidad relacionada y sus datos 

(C4):
Cultivador (cliente), con nombre completo (3 a 60 caracteres), reino de cultivo (Refinamiento
de Qi, Establecimiento de Fundación, Núcleo Dorado o Alma Naciente), secta a la que
pertenece y jade de transmisión (número de 9 dígitos). Un cultivador puede tener varios
encargos.
Identificador único 

(C5):
Hierba espiritual: HRB- 4 dígitos. Ejemplo: HRB-0001.
píldora o elixir: DAN, el drago, un guión y 4 dígitos. ejemplo; DAN9-0123.
Tesoro de uso externo: BST- y 4 dígitos. Ejemplo BST-0101.
Valores del estado, en orden (C6):
Encargado, En refinamiento, Listo para retiro y Entregado .
Variantes 

(R2 y R3):
● R2: como máximo 5 encargos no entregados por cultivador.
● R3: como máximo 50 hierbas, 30 píldoras o elixires y 20 tesoros de uso externo no
entregados (por la capacidad de los hornos de alquimia y del almacén).

### Cómo se interpreta la ficha en el código

Cada fila del registro de pedidos representa un `Encargo`, identificado por un código como
`ENC-0001`. El código del producto identifica su ficha de catálogo. Dos encargos de
`HRB-0001` pueden tener clientes y estados distintos. La búsqueda de encargos admite ambos
códigos, el nombre del cliente y su jade.

R2 cuenta los encargos pendientes de cada cultivador. R3 cuenta los encargos pendientes
de cada tipo entre todos los cultivadores. Un pedido de tres píldoras ocupa un cupo en
cada límite y descuenta tres unidades del stock. La entrega libera el cupo. La cancelación
también libera el cupo, devuelve las unidades al stock y muestra «Cancelado» en el historial.

Para concretar el Qi, este proyecto usa la pureza como número de 1 a 100. Cada hierba
otorga `pureza × (edad / 100.0)` por unidad. Su reino mínimo es Refinamiento de Qi de 100
a 999 años, Establecimiento de Fundación de 1.000 a 2.999, Núcleo Dorado de 3.000 a 5.999
y Alma Naciente de 6.000 a 10.000. Cada píldora otorga `pureza × grado` por unidad y usa
el reino mínimo indicado en su ficha. En ambos casos hay riesgo si el reino del cliente
está por debajo del mínimo.
