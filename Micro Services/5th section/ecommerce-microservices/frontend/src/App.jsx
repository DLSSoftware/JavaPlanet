import { useEffect, useState } from "react";
import { USERS, PRODUCTS, ORDERS, call } from "./api";

export default function App() {
  const [user, setUser] = useState(null);
  const [mode, setMode] = useState("login");
  const [form, setForm] = useState({ name: "", email: "", password: "", address: "" });
  const [view, setView] = useState("shop");
  const [products, setProducts] = useState([]);
  const [cart, setCart] = useState({});
  const [orders, setOrders] = useState([]);
  const [method, setMethod] = useState("CARD");
  const [msg, setMsg] = useState("");

  const run = async (fn) => {
    try { setMsg(""); await fn(); } catch (e) { setMsg(e.message); }
  };

  useEffect(() => { run(async () => setProducts(await call(PRODUCTS))); }, []);

  const submitAuth = () => run(async () => {
    const data = mode === "login"
      ? await call(USERS + "/login", "POST", { email: form.email, password: form.password })
      : await call(USERS + "/register", "POST", form);
    setUser(data);
  });

  const loadOrders = () => run(async () => setOrders(await call(`${ORDERS}/user/${user.id}`)));

  const addToCart = (p) => setCart({ ...cart, [p.id]: (cart[p.id] || 0) + 1 });
  const cartItems = Object.entries(cart).map(([id, qty]) => ({ product: products.find((p) => p.id === Number(id)), qty }));
  const total = cartItems.reduce((sum, c) => sum + c.product.price * c.qty, 0);

  const checkout = () => run(async () => {
    const order = await call(ORDERS, "POST", {
      userId: user.id,
      paymentMethod: method,
      items: cartItems.map((c) => ({ productId: c.product.id, quantity: c.qty })),
    });
    setCart({});
    setMsg(`Order #${order.id} is ${order.status} (total ₹${order.totalAmount})`);
    setView("orders");
    setOrders(await call(`${ORDERS}/user/${user.id}`));
  });

  if (!user) {
    return (
      <div className="card auth">
        <h2>{mode === "login" ? "Login" : "Register"}</h2>
        {mode === "register" && (
          <>
            <input placeholder="Name" onChange={(e) => setForm({ ...form, name: e.target.value })} />
            <input placeholder="Address" onChange={(e) => setForm({ ...form, address: e.target.value })} />
          </>
        )}
        <input placeholder="Email" onChange={(e) => setForm({ ...form, email: e.target.value })} />
        <input placeholder="Password" type="password" onChange={(e) => setForm({ ...form, password: e.target.value })} />
        <button onClick={submitAuth}>{mode === "login" ? "Login" : "Create account"}</button>
        <a onClick={() => setMode(mode === "login" ? "register" : "login")}>
          {mode === "login" ? "New here? Register" : "Have an account? Login"}
        </a>
        {msg && <p className="error">{msg}</p>}
      </div>
    );
  }

  return (
    <div className="container">
      <header>
        <h1>E-Commerce Platform</h1>
        <nav>
          <button onClick={() => setView("shop")}>Shop</button>
          <button onClick={() => setView("cart")}>Cart ({Object.keys(cart).length})</button>
          <button onClick={() => { setView("orders"); loadOrders(); }}>My Orders</button>
          <span>Hi, {user.name}</span>
        </nav>
      </header>
      {msg && <p className="error">{msg}</p>}

      {view === "shop" && (
        <div className="grid">
          {products.map((p) => (
            <div className="card" key={p.id}>
              <h3>{p.name}</h3>
              <p>{p.description}</p>
              <strong>₹{p.price}</strong>
              <button onClick={() => addToCart(p)}>Add to cart</button>
            </div>
          ))}
        </div>
      )}

      {view === "cart" && (
        <div className="card">
          <h2>Your Cart</h2>
          {cartItems.length === 0 && <p>Cart is empty.</p>}
          {cartItems.map((c) => (
            <p key={c.product.id}>{c.product.name} × {c.qty} = ₹{c.product.price * c.qty}</p>
          ))}
          {cartItems.length > 0 && (
            <>
              <h3>Total: ₹{total}</h3>
              <select value={method} onChange={(e) => setMethod(e.target.value)}>
                <option>CARD</option><option>UPI</option><option>NET_BANKING</option>
              </select>
              <button onClick={checkout}>Place Order</button>
            </>
          )}
        </div>
      )}

      {view === "orders" && (
        <div>
          {orders.length === 0 && <p>No orders yet.</p>}
          {orders.map((o) => (
            <div className="card" key={o.id}>
              <h3>Order #{o.id} — {o.status}</h3>
              {o.items.map((i) => <p key={i.id}>{i.productName} × {i.quantity} (₹{i.price})</p>)}
              <strong>Total: ₹{o.totalAmount}</strong>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
