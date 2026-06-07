<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

require_once __DIR__ . '/../service/EntryService.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(["success" => false, "message" => "Method not allowed"]);
    exit;
}

$input = json_decode(file_get_contents("php://input"), true);

if (empty($input['name']) || empty($input['phone'])) {
    echo json_encode(["success" => false, "message" => "Missing fields"]);
    exit;
}

$svc    = new EntryService();
$status = $svc->save($input['name'], $input['phone'], "mobile");

match ($status) {
    "duplicate" => print json_encode(["success" => false, "message" => "Duplicate entry", "duplicate" => true]),
    "inserted"  => print json_encode(["success" => true,  "message" => "Contact saved"]),
    default     => print json_encode(["success" => false, "message" => "Insert failed"]),
};
?>
