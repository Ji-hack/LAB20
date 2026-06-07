<?php
class Database {
    private string $host     = "localhost:3307";
    private string $dbName   = "phonebook";
    private string $user     = "root";
    private string $pass     = "";
    public  ?PDO   $conn     = null;

    public function connect(): ?PDO {
        try {
            $dsn = "mysql:host={$this->host};dbname={$this->dbName};charset=utf8mb4";
            $this->conn = new PDO($dsn, $this->user, $this->pass);
            $this->conn->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
        } catch (PDOException $e) {
            error_log("DB connection error: " . $e->getMessage());
            $this->conn = null;
        }
        return $this->conn;
    }
}
?>
