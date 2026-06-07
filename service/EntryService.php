<?php
require_once __DIR__ . '/../config/Database.php';

class EntryService {
    private PDO    $db;
    private string $tbl = "contacts";

    public function __construct() {
        $database  = new Database();
        $this->db  = $database->connect();
    }

    public function phoneExists(string $phone): bool {
        $stmt = $this->db->prepare("SELECT COUNT(*) FROM {$this->tbl} WHERE phone = :phone");
        $stmt->execute([':phone' => $phone]);
        return (int) $stmt->fetchColumn() > 0;
    }

    public function save(string $name, string $phone, string $src = "mobile"): string {
        if ($this->phoneExists($phone)) return "duplicate";
        $stmt = $this->db->prepare(
            "INSERT INTO {$this->tbl} (name, phone, source) VALUES (:name, :phone, :src)"
        );
        $saved = $stmt->execute([
            ':name'  => trim($name),
            ':phone' => trim($phone),
            ':src'   => $src,
        ]);
        return $saved ? "inserted" : "error";
    }

    public function fetchAll(): array {
        $stmt = $this->db->prepare("SELECT * FROM {$this->tbl} ORDER BY name ASC");
        $stmt->execute();
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function lookup(string $term): array {
        $stmt = $this->db->prepare(
            "SELECT * FROM {$this->tbl} WHERE name LIKE :t OR phone LIKE :t ORDER BY name ASC"
        );
        $stmt->execute([':t' => '%' . trim($term) . '%']);
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function remove(int $id): bool {
        $stmt = $this->db->prepare("DELETE FROM {$this->tbl} WHERE id = :id");
        return $stmt->execute([':id' => $id]);
    }

    public function allPhones(): array {
        $stmt = $this->db->prepare("SELECT phone FROM {$this->tbl}");
        $stmt->execute();
        return array_column($stmt->fetchAll(PDO::FETCH_ASSOC), 'phone');
    }
}
?>
