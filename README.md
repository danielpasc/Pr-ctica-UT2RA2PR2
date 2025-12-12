📝 Práctica UT2 – Integración NUI - Nuevas Implementaciones

1. Ruta elegida: Interacción por Voz

Para esta práctica se ha implementado la ruta NUI basada en voz, utilizando el motor de reconocimiento de voz Vosk.
El usuario puede emitir comandos hablados y el editor ejecuta automáticamente la acción correspondiente dentro de la interfaz Swing.

2. Comandos implementados

Se han implementado todos los comandos obligatorios indicados en la práctica, además del comando opcional de dictado.

Comandos obligatorios

NUEVO → “nuevo”, “nuevo documento” → Limpia el área de texto
ABRIR → “abrir”, “abrir documento” → Abre un archivo de texto
GUARDAR → “guardar”, “guardar documento” → Guarda el archivo actual

Formato

NEGRITA → “negrita” → Aplica estilo negrita
CURSIVA → “cursiva” → Aplica estilo cursiva
COLOR ROJO → “rojo”, “color rojo” → Cambia el color del texto a rojo
COLOR AZUL → “azul”, “color azul” → Cambia el color del texto a azul

Opcional

DICTAR → “dictar …” → Inserta el texto dictado en el documento

3. Dificultades encontradas

Durante el desarrollo surgieron varios desafíos técnicos:

1. Librerías nativas de Vosk (.dll)

El motor Vosk requiere cargar libvosk.dll. Inicialmente aparecía un error indicando que la DLL no era válida.
La solución fue descargar el paquete correcto para Windows, colocarlo en la carpeta native y cargarlo con System.load().

2. Dependencia faltante: JNA

Faltaba la librería jna-5.7.0.jar, lo que provocaba un error de clase no encontrada.
Se solucionó añadiéndola a las librerías referenciadas del proyecto.

3. Estructura del modelo Vosk

El modelo de voz debe contener las carpetas am, conf, graph e ivector.
Si no están correctamente colocadas dentro de vosk-es, el modelo no carga.

4. Procesamiento del texto reconocido

Vosk devuelve un JSON, no texto directo.
Hubo que extraer el campo “text” para poder interpretar los comandos.

5. Arquitectura NUI

Fue necesario implementar:

NuiCommand (enum con los comandos)

NuiListener (interfaz de escucha)

NuiController (interpreta texto y envía comandos)

VozService (hilo que procesa la entrada de voz)

Y enlazarlo con la interfaz Swing del editor.

4. Estado final de la práctica

• Control por voz totalmente funcional
• Comandos NUI implementados y operativos
• Reconocimiento de voz integrado con Swing
• Proyecto estructurado correctamente
• Subido a GitHub en la rama correspondiente
