# Información de Google Maps en Android

## 1. Proceso de creación de una API Key en Google Cloud Platform (GCP)

Para que el mapa funcione en tu aplicación, debes obtener una clave de API (API Key) siguiendo estos pasos:

1.  **Acceder a Google Cloud Console:** Ve a [console.cloud.google.com](https://console.cloud.google.com/).
2.  **Crear un Proyecto:** Si no tienes uno, haz clic en el selector de proyectos y selecciona "Nuevo proyecto".
3.  **Habilitar la API:**
    *   Ve al menú lateral y selecciona "APIs y servicios" > "Biblioteca".
    *   Busca "Maps SDK for Android" y haz clic en "Habilitar".
4.  **Crear Credenciales:**
    *   Ve a "APIs y servicios" > "Credenciales".
    *   Haz clic en "+ CREAR CREDENCIALES" y elige "Clave de API".
    *   Se generará tu clave. **Cópiala**.
5.  **Restringir la Clave (Recomendado):**
    *   Edita la clave recién creada.
    *   En "Restricciones de aplicación", selecciona "Aplicaciones de Android".
    *   Añade el nombre del paquete de tu app (`com.uth.appmaps`) y la huella digital SHA-1 de tu certificado de depuración/producción.
    *   En "Restricciones de API", selecciona "Restringir clave" y elige "Maps SDK for Android".
6.  **Configurar en el Proyecto:**
    *   Pega tu clave en el archivo `AndroidManifest.xml` reemplazando `YOUR_API_KEY_HERE`.

---

## 2. Ventajas y Desventajas de usar Google Maps

### Ventajas
*   **Precisión y Cobertura:** Es uno de los servicios de mapas más precisos y con mayor cobertura global.
*   **Funcionalidades Avanzadas:** Ofrece Street View, rutas de tráfico en tiempo real, búsqueda de lugares (Places API) y más.
*   **Documentación Extensa:** Google proporciona guías detalladas y una comunidad muy activa.
*   **Integración:** Se integra perfectamente con el ecosistema de Google y servicios de ubicación de Android.

### Desventajas
*   **Costo:** Aunque tiene un nivel gratuito generoso ($200 USD mensuales de crédito), puede volverse costoso para aplicaciones con un volumen de tráfico muy alto.
*   **Privacidad:** Requiere el envío de datos de ubicación a los servidores de Google.
*   **Dependencia:** Estás atado a las políticas de uso y cambios en los precios de Google.
*   **Tamaño de la App:** Incluir los servicios de Play Services puede aumentar ligeramente el tamaño del APK.

---

## 3. Instrucciones para la App
*   La app solicita permisos de ubicación automáticamente.
*   Muestra el mapa centrado en tu posición actual.
*   Coloca un marcador y actualiza las coordenadas en la parte inferior de la pantalla.
