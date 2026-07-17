# Guía de reglas sintácticas

Esta guía muestra las reglas que utiliza el compilador para reconocer la estructura del código.

## Programa y clase

| Regla | Producción                                                               | ¿Cómo funciona?                                                     |
| ----: | ------------------------------------------------------------------------ | ------------------------------------------------------------------- |
|     1 | `Program → ClassDeclaration`                                             | Indica que todo programa debe contener una declaración de clase.    |
|     2 | `ClassDeclaration → PublicOpt class IDENTIF { ClassMembers MainMethod }` | Define la estructura completa de una clase.                         |
|     3 | `PublicOpt → public`                                                     | Permite utilizar `public` antes de la clase o del método principal. |
|     4 | `PublicOpt → ε`                                                          | Indica que `public` es opcional.                                    |
|     5 | `ClassMembers → LocalVar ClassMembers`                                   | Permite declarar variables antes del método principal.              |
|     6 | `ClassMembers → ε`                                                       | Indica que la clase puede no tener variables globales.              |

## Método principal y bloques

| Regla | Producción                                         | ¿Cómo funciona?                                         |
| ----: | -------------------------------------------------- | ------------------------------------------------------- |
|     7 | `MainMethod → PublicOpt void ICO ( ) Block`        | Reconoce el método principal obligatorio llamado `ICO`. |
|     8 | `Block → { BlockStatements }`                      | Define un bloque entre llaves.                          |
|     9 | `BlockStatements → BlockStatement BlockStatements` | Permite que un bloque contenga una o más instrucciones. |
|    10 | `BlockStatements → ε`                              | Permite que un bloque esté vacío.                       |

## Instrucciones

| Regla | Producción                             | ¿Cómo funciona?                                    |
| ----: | -------------------------------------- | -------------------------------------------------- |
|    11 | `BlockStatement → LocalVar`            | Reconoce una declaración de variable.              |
|    12 | `BlockStatement → Assignment`          | Reconoce una asignación.                           |
|    13 | `BlockStatement → PrintStatement`      | Reconoce una instrucción `Pantalla`.               |
|    14 | `BlockStatement → IfStatement`         | Reconoce una condición `if`.                       |
|    15 | `BlockStatement → Block`               | Permite colocar un bloque dentro de otro bloque.   |
|    16 | `BlockStatement → ;`                   | Reconoce una instrucción vacía.                    |
|    17 | `BlockStatement → ExpressionStatement` | Reconoce una expresión terminada con punto y coma. |

## Variables y tipos de datos

| Regla | Producción                                    | ¿Cómo funciona?                                       |
| ----: | --------------------------------------------- | ----------------------------------------------------- |
|    18 | `LocalVar → Type IDENTIF InitializationOpt ;` | Declara una variable con un valor opcional.           |
|    19 | `Type → int`                                  | Reconoce el tipo de dato entero.                      |
|    20 | `Type → string`                               | Reconoce el tipo de dato de texto.                    |
|    21 | `InitializationOpt → = Expression`            | Permite asignar un valor durante la declaración.      |
|    22 | `InitializationOpt → ε`                       | Permite declarar una variable sin asignarle un valor. |

## Asignaciones e impresión

| Regla | Producción                                   | ¿Cómo funciona?                                      |
| ----: | -------------------------------------------- | ---------------------------------------------------- |
|    23 | `Assignment → IDENTIF = Expression ;`        | Asigna el resultado de una expresión a una variable. |
|    24 | `PrintStatement → Pantalla ( Expression ) ;` | Muestra una expresión mediante `Pantalla`.           |

## Condiciones

| Regla | Producción                                             | ¿Cómo funciona?                                          |
| ----: | ------------------------------------------------------ | -------------------------------------------------------- |
|    25 | `IfStatement → if ( Condition ) Block ElseOpt`         | Define una condición `if` con un `else` opcional.        |
|    26 | `ElseOpt → else Block`                                 | Agrega un bloque `else`.                                 |
|    27 | `ElseOpt → ε`                                          | Permite utilizar un `if` sin `else`.                     |
|    28 | `Condition → Expression RelationalOperator Expression` | Compara dos expresiones mediante un operador relacional. |

## Operadores relacionales

| Regla | Producción                | ¿Cómo funciona?                                 |
| ----: | ------------------------- | ----------------------------------------------- |
|    29 | `RelationalOperator → >`  | Compara si el valor izquierdo es mayor.         |
|    30 | `RelationalOperator → <`  | Compara si el valor izquierdo es menor.         |
|    31 | `RelationalOperator → >=` | Compara si el valor izquierdo es mayor o igual. |
|    32 | `RelationalOperator → <=` | Compara si el valor izquierdo es menor o igual. |
|    33 | `RelationalOperator → ==` | Compara si los dos valores son iguales.         |
|    34 | `RelationalOperator → !=` | Compara si los dos valores son diferentes.      |

## Suma y resta

| Regla | Producción                               | ¿Cómo funciona?                                         |
| ----: | ---------------------------------------- | ------------------------------------------------------- |
|    35 | `Expression → Term ExpressionTail`       | Una expresión comienza con un término.                  |
|    36 | `ExpressionTail → + Term ExpressionTail` | Permite continuar una expresión con una suma.           |
|    37 | `ExpressionTail → - Term ExpressionTail` | Permite continuar una expresión con una resta.          |
|    38 | `ExpressionTail → ε`                     | Indica que la expresión ya no tiene más sumas o restas. |

## Multiplicación y división

| Regla | Producción                    | ¿Cómo funciona?                                                      |
| ----: | ----------------------------- | -------------------------------------------------------------------- |
|    39 | `Term → Unary TermTail`       | Un término comienza con un valor que puede tener signo.              |
|    40 | `TermTail → * Unary TermTail` | Permite continuar un término con una multiplicación.                 |
|    41 | `TermTail → / Unary TermTail` | Permite continuar un término con una división.                       |
|    42 | `TermTail → ε`                | Indica que el término ya no tiene más multiplicaciones o divisiones. |

## Valores y expresiones

| Regla | Producción                | ¿Cómo funciona?                                 |
| ----: | ------------------------- | ----------------------------------------------- |
|    43 | `Unary → - Unary`         | Reconoce un número o expresión negativa.        |
|    44 | `Unary → Factor`          | Reconoce un valor sin signo negativo.           |
|    45 | `Factor → INTEGER`        | Reconoce un número entero.                      |
|    46 | `Factor → TEXT`           | Reconoce una cadena de texto.                   |
|    47 | `Factor → IDENTIF`        | Reconoce una variable.                          |
|    48 | `Factor → ( Expression )` | Permite agrupar una expresión entre paréntesis. |

## Significado de los elementos

| Elemento     | Significado                             |
| ------------ | --------------------------------------- |
| `IDENTIF`    | Nombre de una clase o variable.         |
| `INTEGER`    | Número entero.                          |
| `TEXT`       | Cadena de texto entre comillas.         |
| `ε`          | La parte puede quedar vacía.            |
| `Expression` | Operación, valor o variable.            |
| `Block`      | Conjunto de instrucciones entre llaves. |
