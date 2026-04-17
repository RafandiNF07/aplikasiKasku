import express from 'express';
import cors from 'cors';
import { pool, initializeDatabase, hashPassword } from './database.js';

const app = express();
const port = Number(process.env.PORT || 8000);

app.use(cors());
app.use(express.json());

app.get('/health', (_, response) => {
  response.json({ success: true, message: 'ok' });
});

app.post('/auth/login', async (request, response) => {
  const { username, password } = request.body ?? {};

  if (!username || !password) {
    return response.status(400).json({ success: false, message: 'Username dan password wajib diisi' });
  }

  const [rows] = await pool.query(
    `SELECT id, username, display_name AS displayName, role_name AS role
     FROM app_users
     WHERE username = ? AND password_hash = ? AND is_active = 1
     LIMIT 1`,
    [username, hashPassword(password)]
  );

  if (rows.length === 0) {
    return response.status(401).json({ success: false, message: 'Username atau password salah' });
  }

  response.json(rows[0]);
});

app.post('/purchases', async (request, response) => {
  const body = request.body ?? {};
  const totalCost = (Number(body.quantity) || 0) * (Number(body.unitCost) || 0) + (Number(body.additionalCost) || 0);

  if (!body.invoiceNo || !body.purchaseAtMillis || !body.supplierName || !body.productName || !body.sku || !body.category || Number(body.quantity) <= 0 || Number(body.unitCost) <= 0 || !body.paymentStatus) {
    return response.status(400).json({ success: false, message: 'Data pembelian belum lengkap' });
  }

  await pool.query(
    `INSERT INTO purchase_transactions
      (invoice_no, purchase_at, supplier_name, product_name, sku, category, quantity, unit_cost, additional_cost, payment_status, total_cost, created_by)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    [
      body.invoiceNo,
      Number(body.purchaseAtMillis),
      body.supplierName,
      body.productName,
      body.sku,
      body.category,
      Number(body.quantity),
      Number(body.unitCost),
      Number(body.additionalCost) || 0,
      body.paymentStatus,
      totalCost,
      body.createdBy ?? null
    ]
  );

  response.json({ success: true, message: 'Pembelian tersimpan' });
});

app.post('/sales', async (request, response) => {
  const body = request.body ?? {};
  const netRevenue = (Number(body.quantity) || 0) * (Number(body.unitPrice) || 0) - (Number(body.discountTotal) || 0);

  if (!body.receiptNo || !body.soldAtMillis || !body.productName || !body.sku || !body.category || Number(body.quantity) <= 0 || Number(body.unitPrice) <= 0 || !body.paymentMethod || !body.cashierName) {
    return response.status(400).json({ success: false, message: 'Data penjualan belum lengkap' });
  }

  await pool.query(
    `INSERT INTO sale_transactions
      (receipt_no, sold_at, customer_name, product_name, sku, category, quantity, unit_price, discount_total, net_revenue, payment_method, cashier_name, created_by)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    [
      body.receiptNo,
      Number(body.soldAtMillis),
      body.customerName || '-',
      body.productName,
      body.sku,
      body.category,
      Number(body.quantity),
      Number(body.unitPrice),
      Number(body.discountTotal) || 0,
      netRevenue,
      body.paymentMethod,
      body.cashierName,
      body.createdBy ?? null
    ]
  );

  response.json({ success: true, message: 'Penjualan tersimpan' });
});

app.get('/dashboard/summary', async (_, response) => {
  const [rows] = await pool.query(`
    SELECT
      IFNULL((SELECT SUM(total_cost) FROM purchase_transactions), 0) AS totalPurchaseSpend,
      IFNULL((SELECT SUM(net_revenue) FROM sale_transactions), 0) AS totalSalesRevenue,
      IFNULL((
        SELECT SUM(s.quantity * COALESCE(p.avg_cost, 0))
        FROM sale_transactions s
        LEFT JOIN (
          SELECT sku, IFNULL(SUM(total_cost) / NULLIF(SUM(quantity), 0), 0) AS avg_cost
          FROM purchase_transactions
          GROUP BY sku
        ) p ON p.sku = s.sku
      ), 0) AS totalHpp,
      IFNULL((SELECT SUM(quantity) FROM purchase_transactions) - (SELECT SUM(quantity) FROM sale_transactions), 0) AS stockBalance
  `);

  const summary = rows[0];
  summary.grossProfit = Number(summary.totalSalesRevenue) - Number(summary.totalHpp);
  response.json(summary);
});

app.get('/transactions/recent', async (request, response) => {
  const limit = Math.max(1, Math.min(Number(request.query.limit) || 10, 100));
  const [rows] = await pool.query(
    `SELECT entryType, code, title, subtitle, amount, dateLabel, isPositive
     FROM (
       SELECT
         'PURCHASE' AS entryType,
         invoice_no AS code,
         product_name AS title,
         CONCAT('Supplier: ', supplier_name, ' | Qty: ', quantity, ' | ', payment_status) AS subtitle,
         total_cost AS amount,
         DATE_FORMAT(FROM_UNIXTIME(purchase_at / 1000), '%d %b %Y %H:%i') AS dateLabel,
         0 AS isPositive,
         purchase_at AS sortTime
       FROM purchase_transactions
       UNION ALL
       SELECT
         'SALE' AS entryType,
         receipt_no AS code,
         product_name AS title,
         CONCAT('Pelanggan: ', customer_name, ' | Kasir: ', cashier_name, ' | ', payment_method) AS subtitle,
         net_revenue AS amount,
         DATE_FORMAT(FROM_UNIXTIME(sold_at / 1000), '%d %b %Y %H:%i') AS dateLabel,
         1 AS isPositive,
         sold_at AS sortTime
       FROM sale_transactions
     ) feed
     ORDER BY sortTime DESC
     LIMIT ?`,
    [limit]
  );

  const normalizedRows = rows.map(item => ({
    ...item,
    amount: Number(item.amount),
    isPositive: Number(item.isPositive) === 1
  }));

  response.json(normalizedRows);
});

async function start() {
  const maxAttempts = 30;
  for (let attempt = 1; attempt <= maxAttempts; attempt += 1) {
    try {
      await initializeDatabase();
      app.listen(port, () => {
        console.log(`Cashflow API running on port ${port}`);
      });
      return;
    } catch (error) {
      if (attempt === maxAttempts) {
        console.error('Failed to start API:', error);
        process.exit(1);
      }

      await new Promise(resolve => setTimeout(resolve, 2000));
    }
  }
}

start();