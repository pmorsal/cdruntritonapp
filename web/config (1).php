<?php
/************************************
 * config.php
 ************************************/

// Función para cargar variables desde un archivo .env
function loadEnv($path) {
    if (!file_exists($path)) return;
    $lines = file($path, FILE_IGNORE_NEW_LINES | FILE_SKIP_EMPTY_LINES);
    foreach ($lines as $line) {
        // Ignorar comentarios
        if (strpos(trim($line), '#') === 0) continue;
        list($key, $value) = explode('=', $line, 2);
        putenv(trim($key) . "=" . trim($value));
    }
}

// Cargamos el archivo .env (ajusta la ruta si es necesario)
loadEnv(__DIR__ . '/.env');

// Valores leídos desde el .env
define("PAYPAL_CLIENT_ID", getenv("PAYPAL_CLIENT_ID"));
define("PAYPAL_SECRET",    getenv("PAYPAL_SECRET"));
define("PAYPAL_MODE",      getenv("PAYPAL_MODE") == "live" ? "live" : "sandbox");
define("CURRENCY",         getenv("CURRENCY") ?: "EUR");

// Definimos la base URL de la API según sea Sandbox o Live
define("PAYPAL_API_BASE", (PAYPAL_MODE === "live")
    ? "https://api-m.paypal.com"
    : "https://api-m.sandbox.paypal.com"
);

// ======================================================================
// AHORA definimos las constantes que tu Paypal.class.php usa internamente
// ======================================================================
define("CLIENT_ID",     PAYPAL_CLIENT_ID);
define("CLIENT_SECRET", PAYPAL_SECRET);
define("AUTH_API",      PAYPAL_API_BASE . "/v1/oauth2/token");
define("ORDERS_API",    PAYPAL_API_BASE . "/v2/checkout/orders/");

// NOTA: Hemos eliminado la función getPayPalAccessToken() de aquí porque
// tu Paypal.class.php ya tiene su propia lógica para obtener el token.


