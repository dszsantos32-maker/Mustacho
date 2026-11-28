# Mustacho

Aplicación móvil minimalista y directa desarrollada en **Kotlin puro** para el **control de peso y seguimiento del Índice de Masa Corporal (IMC)**, diseñada con un tema oscuro y un enfoque práctico en los datos estadísticos.

## Características

* **Gestión de estatura:** Visualización y edición rápida de la estatura del perfil (por ejemplo, `165.0 cm`) para calcular métricas personalizadas.
* **Resumen general y estadísticas:**
  * Cálculo automático del **IMC** a partir del último peso registrado.
  * Métricas del historial: **mínimo**, **máximo**, **media**, **mediana** y **moda aproximada** (en rangos de ~0.1 kg).
  * **Peso de referencia** calculado para un IMC objetivo de 22.
* **Historial agrupado por mes:** Registros ordenados con fecha, hora y peso con precisión decimal (por ejemplo, `60.05 kg`), agrupados por año y mes.
* **Edición y borrado intuitivo:** Opción de mantener pulsado un registro para editarlo o eliminarlo.
* **Registro rápido:** Botón flotante (`+`) para añadir nuevas mediciones en segundos.

## Capturas de pantalla

> Agrega aquí la captura de la pantalla principal de **Mustacho** mostrando el resumen estadístico y el historial mensual.

## Instalación y uso

1. Clona este repositorio:
   ```bash
   git clone [https://github.com/usuario/mustacho.git](https://github.com/usuario/mustacho.git)
