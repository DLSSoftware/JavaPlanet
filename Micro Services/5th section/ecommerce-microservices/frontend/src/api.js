export const USERS = "http://localhost:8081/api/users";
export const PRODUCTS = "http://localhost:8082/api/products";
export const ORDERS = "http://localhost:8085/api/orders";

export async function call(url, method = "GET", body) {
  const res = await fetch(url, {
    method,
    headers: { "Content-Type": "application/json" },
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch { data = text; }
  if (!res.ok) throw new Error((data && data.message) || text || "Request failed");
  return data;
}
