<?php
/************************************
 * Paypal.class.php
 ************************************/
include_once 'config.php';

class Paypal
{
    /**
     * Valida la orden en PayPal y retorna la respuesta completa en un array asociativo.
     * @param string $orderId
     * @return mixed (array asociativo con datos de PayPal o false si falla)
     */
    public function validate($orderId)
    {
        // 1) Obtenemos access_token
        $accessToken = $this->getAccessToken();
        if (!$accessToken) {
            return false;
        }

        // 2) Llamamos al endpoint /v2/checkout/orders/{orderId} para obtener la info
        $ch = curl_init();
        curl_setopt($ch, CURLOPT_URL, ORDERS_API . $orderId);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_CUSTOMREQUEST, 'GET');
        curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, false);  
        curl_setopt($ch, CURLOPT_HTTPHEADER, array(
            'Content-Type: application/json',
            'Authorization: Bearer ' . $accessToken
        ));

        $result = json_decode(curl_exec($ch), true);
        $error  = curl_error($ch);
        curl_close($ch);

        if ($error) {
            return false;
        }
        return !empty($result) ? $result : false;
    }

    /**
     * Devuelve el access_token de PayPal para las llamadas posteriores
     */
    private function getAccessToken()
    {
        $ch = curl_init();
        curl_setopt($ch, CURLOPT_URL, AUTH_API);               // define('AUTH_API', ...)
        curl_setopt($ch, CURLOPT_POST, true);
        curl_setopt($ch, CURLOPT_HEADER, false);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, false);

        // Autenticaci¨®n con tus credenciales (CLIENT_ID y CLIENT_SECRET)
        curl_setopt($ch, CURLOPT_USERPWD, CLIENT_ID . ':' . CLIENT_SECRET);

        // Datos para el body
        curl_setopt($ch, CURLOPT_POSTFIELDS, "grant_type=client_credentials");

        $response = json_decode(curl_exec($ch));
        $error    = curl_error($ch);
        curl_close($ch);

        if ($error || empty($response->access_token)) {
            return false;
        }
        return $response->access_token;
    }
}




