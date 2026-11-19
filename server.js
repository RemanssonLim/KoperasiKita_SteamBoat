require('dotenv').config();
const app = require('./src/app');

const PORT = process.env.PORT || 3000;

app.listen(PORT, () => {
  console.log(`Server berjalan pada http://localhost:${PORT}`);
  console.log(`GraphQL Sandbox aktif di http://localhost:${PORT}/graphql`);
});