import axios from "axios";

// One shared axios instance for the whole app.
// From week 4 an interceptor here will add the JWT token to every request.
const client = axios.create({
  baseURL: "/api",
  timeout: 10000,
});

export async function getHealth() {
  const res = await client.get("/health");
  return res.data;
}

export default client;
