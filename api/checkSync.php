<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

require_once __DIR__ . '/../service/EntryService.php';

$input       = json_decode(file_get_contents("php://input"), true);
$appPhones   = $input['phones'] ?? [];

$svc         = new EntryService();
$serverPhones = $svc->allPhones();

$missingOnApp = [];
foreach ($serverPhones as $phone) {
    if (!in_array($phone, $appPhones, true)) {
        $rows = $svc->lookup($phone);
        if (!empty($rows)) {
            $missingOnApp[] = $rows[0];
        }
    }
}

echo json_encode(["missing_on_app" => $missingOnApp]);
?>
