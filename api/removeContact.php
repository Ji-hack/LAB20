<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, DELETE");
header("Access-Control-Allow-Headers: Content-Type");

require_once __DIR__ . '/../service/EntryService.php';

$input = json_decode(file_get_contents("php://input"), true);

if (empty($input['id'])) {
    echo json_encode(["success" => false, "message" => "ID required"]);
    exit;
}

$svc = new EntryService();
$ok  = $svc->remove((int) $input['id']);

echo json_encode([
    "success" => $ok,
    "message" => $ok ? "Contact removed" : "Delete failed",
]);
?>
