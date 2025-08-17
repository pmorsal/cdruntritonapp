<?php 
require_once 'config.php';

// Activar errores para depuración (recuerda desactivarlos en producción)
error_reporting(E_ALL);
ini_set('display_errors', 1);

// Iniciar el buffer de salida para evitar problemas de renderizado
ob_start();

// Obtener el monto enviado desde la app
$amount = isset($_GET['amount']) ? $_GET['amount'] : '0.00';

// Validar que el monto sea numérico y mayor que 0
if (!is_numeric($amount) || $amount <= 0) {
    die("<h2>Error: Monto inválido recibido.</h2>");
}
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pagar con PayPal</title>
    <!-- Incluir el SDK de PayPal sin defer para asegurarnos de que se cargue antes -->
    <script src="https://www.paypal.com/sdk/js?client-id=<?php echo CLIENT_ID; ?>&currency=<?php echo CURRENCY; ?>"></script>
</head>
<body>
    <h2>Seleccione su método de pago</h2>
    <p>Total a pagar: <strong><?php echo number_format($amount, 2); ?> <?php echo CURRENCY; ?></strong></p>

    <!-- Contenedor para los botones de PayPal -->
    <div id="paypal-button-container"></div>

    <!-- Ejecutar el código que usa PayPal después de que el DOM esté cargado -->
    <script>
      document.addEventListener('DOMContentLoaded', function() {
        console.log("🚀 Cargando botones de PayPal...");

        paypal.Buttons({
            createOrder: (data, actions) => {
                console.log("✅ Creando orden de pago en PayPal...");
                return actions.order.create({
                    intent: "CAPTURE",
                    purchase_units: [{
                        amount: {
                            currency_code: "<?php echo CURRENCY; ?>",
                            value: "<?php echo $amount; ?>"
                        }
                    }],
                    application_context: {
                        return_url: "https://runtriton.com/paypal/success.php",
                        cancel_url: "https://runtriton.com/paypal/cancel.php",
                        landing_page: "BILLING" // Activa opción de pago con tarjeta
                    }
                });
            },
            onApprove: (data, actions) => {
             console.log("✅ Pago aprobado. Capturando orden...");
             return actions.order.capture().then(function(orderData) {
               console.log("🎉 Pago capturado: ", orderData);

                // Obtenemos un "ref_id" (p.ej. orderData.id o lo que quieras)
                const refId = orderData.id;

                // En lugar de success.php, usamos un deep link:
                // runtriton://cuota_pagada?ref_id=XXXX
                    window.location.href = "runtriton://pago_exitoso?ref_id=" + refId;
                }).catch(error => {
                    console.error("❌ Error al capturar el pago:", error);
                });
            },
            onCancel: (data) => {
                console.log("⚠️ Pago cancelado");
                // Redirigir a la página de cancelación
                window.location.href = "https://runtriton.com/paypal/cancel.php";
            },
            onError: (err) => {
                console.error("❌ Error con PayPal:", err);
            }
        }).render('#paypal-button-container');
      });
    </script>
</body>
</html>
<?php
// Forzar el renderizado inmediato del contenido
ob_end_flush();
?>






