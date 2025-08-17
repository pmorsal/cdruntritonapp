<?php
/************************************
 * paypal_validate.php
 ************************************/
require_once 'config.php';
require_once 'Paypal.class.php';

$paypal = new Paypal();

// Respuesta por defecto (error)
$response = array(
    'status' => 100,
    'msg'    => 'Error to validate order.'
);

// Verificamos si recibimos el order_id por POST
if (!empty($_POST['order_id'])) {
    try {
        // Llamamos a la clase para validar en PayPal
        $order = $paypal->validate($_POST['order_id']);
    } catch(Exception $e) {
        $error = $e->getMessage();
    }

    if (!empty($order)) {
        // Revisamos la información devuelta
        // Chequeamos si la orden está COMPLETED
        if (!empty($order['purchase_units'][0])) {
            $purchase_unit = $order['purchase_units'][0];
            if (!empty($purchase_unit['payments']['captures'][0])) {
                $payment_capture = $purchase_unit['payments']['captures'][0];
                $transaction_id  = $payment_capture['id'];
                $statusPago      = $payment_capture['status'];
            }
        }

        if (!empty($statusPago) && $statusPago === 'COMPLETED') {
            // Por ejemplo, encriptamos la transacción para enviar al front
            $refId = base64_encode($transaction_id);

            // (Opcional) Guardar en la BD la info del pago
            // guardarCompraEnBD($transaction_id, ...);

            $response = array(
                'status' => 21,  // código de "éxito" (puedes usar el que quieras)
                'msg'    => 'Success.',
                'ref_id' => $refId
            );
        } else {
            // El estado no es "COMPLETED"
            $response['msg'] = 'Order status is not completed.';
        }
    } else {
        $response['msg'] = isset($error) ? $error : 'No order data.';
    }
}

// Devolvemos la respuesta en JSON
echo json_encode($response);


