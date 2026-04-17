import mysql from 'mysql2/promise';
import { createHash } from 'crypto';

const dbConfig = {
  host: process.env.DB_HOST || 'db',
  port: Number(process.env.DB_PORT || 3306),
  user: process.env.DB_USER || 'root',
  password: process.env.DB_PASSWORD || 'password',
  database: process.env.DB_DATABASE || 'cashflow_db',
  waitForConnections: true,
  connectionLimit: 10,
  queueLimit: 0
};

export const pool = mysql.createPool(dbConfig);

export function hashPassword(password) {
  return createHash('sha256').update(password).digest('hex');
}

async function ensureAdminUser(connection) {
  const [rows] = await connection.query('SELECT id FROM app_users WHERE username = ? LIMIT 1', ['admin']);
  if (rows.length > 0) {
    return;
  }

  await connection.query(
    'INSERT INTO app_users (username, display_name, password_hash, role_name, is_active) VALUES (?, ?, ?, ?, ?)',
    ['admin', 'Administrator', hashPassword('admin123'), 'ADMIN', 1]
  );
}

export async function initializeDatabase() {
  const connection = await pool.getConnection();

  try {
    await connection.query(`
      CREATE TABLE IF NOT EXISTS app_users (
        id BIGINT AUTO_INCREMENT PRIMARY KEY,
        username VARCHAR(60) NOT NULL UNIQUE,
        display_name VARCHAR(120) NOT NULL,
        password_hash VARCHAR(64) NOT NULL,
        role_name VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
        is_active TINYINT(1) NOT NULL DEFAULT 1,
        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    `);

    await connection.query(`
      CREATE TABLE IF NOT EXISTS purchase_transactions (
        id BIGINT AUTO_INCREMENT PRIMARY KEY,
        invoice_no VARCHAR(80) NOT NULL UNIQUE,
        purchase_at BIGINT NOT NULL,
        supplier_name VARCHAR(150) NOT NULL,
        product_name VARCHAR(150) NOT NULL,
        sku VARCHAR(80) NOT NULL,
        category VARCHAR(80) NOT NULL,
        quantity INT NOT NULL,
        unit_cost BIGINT NOT NULL,
        additional_cost BIGINT NOT NULL DEFAULT 0,
        payment_status VARCHAR(30) NOT NULL,
        total_cost BIGINT NOT NULL,
        created_by BIGINT NULL,
        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        INDEX idx_purchase_sku (sku),
        INDEX idx_purchase_date (purchase_at),
        CONSTRAINT fk_purchase_user FOREIGN KEY (created_by) REFERENCES app_users(id) ON DELETE SET NULL
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    `);

    await connection.query(`
      CREATE TABLE IF NOT EXISTS sale_transactions (
        id BIGINT AUTO_INCREMENT PRIMARY KEY,
        receipt_no VARCHAR(80) NOT NULL UNIQUE,
        sold_at BIGINT NOT NULL,
        customer_name VARCHAR(150) NOT NULL DEFAULT '-',
        product_name VARCHAR(150) NOT NULL,
        sku VARCHAR(80) NOT NULL,
        category VARCHAR(80) NOT NULL,
        quantity INT NOT NULL,
        unit_price BIGINT NOT NULL,
        discount_total BIGINT NOT NULL DEFAULT 0,
        net_revenue BIGINT NOT NULL,
        payment_method VARCHAR(30) NOT NULL,
        cashier_name VARCHAR(120) NOT NULL,
        created_by BIGINT NULL,
        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        INDEX idx_sale_sku (sku),
        INDEX idx_sale_date (sold_at),
        CONSTRAINT fk_sale_user FOREIGN KEY (created_by) REFERENCES app_users(id) ON DELETE SET NULL
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    `);

    await ensureAdminUser(connection);
  } finally {
    connection.release();
  }
}
