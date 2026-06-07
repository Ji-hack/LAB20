<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");

require_once __DIR__ . '/../service/EntryService.php';

$svc = new EntryService();
echo json_encode($svc->fetchAll());
?>
