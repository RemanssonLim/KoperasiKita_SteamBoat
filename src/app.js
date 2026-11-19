// Contoh Doang / Example Penggunaan

// const express = require("express");
// const cors = require("cors");
// const { ApolloServer } = require("@apollo/server");
// const { expressMiddleware } = require("@as-integrations/express5");

// // Import Schema
// const jenisKelaminSchema = require("./graphql/jenis_kelamin/schema");
// const angkatanSchema = require("./graphql/angkatan/schema");
// const mahasiswaSchema = require("./graphql/mahasiswa/schema");
// const programStudiSchema = require("./graphql/program_studi/schema");

// // Import Resolvers
// const jenisKelaminResolvers = require("./graphql/jenis_kelamin/resolvers");
// const angkatanResolvers = require("./graphql/angkatan/resolvers");
// const mahasiswaResolvers = require("./graphql/mahasiswa/resolvers");
// const programStudiResolvers = require("./graphql/program_studi/resolvers");

// const app = express();

// const baseSchema = `#graphql
//   type Query {
//     _empty: String
//   }
//   type Mutation {
//     _empty: String
//   }
// `;

// const typeDefs = [
//   baseSchema,
//   jenisKelaminSchema,
//   angkatanSchema,
//   mahasiswaSchema,
//   programStudiSchema,
// ];

// const resolvers = [
//   jenisKelaminResolvers,
//   angkatanResolvers,
//   mahasiswaResolvers,
//   programStudiResolvers,
// ];

// const server = new ApolloServer({
//   typeDefs,
//   resolvers,
// });

// async function startGraphQL() {
//   await server.start();

//   app.use(cors());
//   app.use(express.json());

//   app.get("/", (req, res) => {
//     res.json({
//       message: "API Mahasiswa berjalan Dan Sukses",
//       port: process.env.PORT,
//     });
//   });

//   app.use("/graphql", expressMiddleware(server));
// }

// startGraphQL();

// module.exports = app;



require("dotenv").config();

const express = require("express");
const cors = require("cors");
const { ApolloServer } = require("@apollo/server");
const { expressMiddleware } = require("@as-integrations/express5");

const sequelize = require("./config/database");
const transaksiSchema = require("./graphql/transaksi/schema");
const transaksiResolvers = require("./graphql/transaksi/resolvers");

const app = express();

const server = new ApolloServer({
  typeDefs: [transaksiSchema],
  resolvers: [transaksiResolvers],
});

async function startGraphQL() {
  await sequelize.authenticate();
  console.log("Database MySQL berhasil terhubung");

  await server.start();

  app.use(cors());
  app.use(express.json());

  app.get("/", (req, res) => {
    res.json({
      message: "API Transaksi berjalan dan sukses",
      port: process.env.PORT,
    });
  });

  app.use("/graphql", expressMiddleware(server));
}

startGraphQL().catch((error) => {
  console.error("Gagal menjalankan server:", error);
});

module.exports = app;

