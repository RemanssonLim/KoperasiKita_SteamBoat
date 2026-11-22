const typeDefs = `#graphql
  type Transaksi {
    id: ID!
    ukm_name: String!
    type: String!
    amount: Float!
    notes: String!
    upload_file: String
    created_by: Int!
    transaction_date: String!
    created_at: String
    updated_at: String
  }

  type Query {
    transaksi: [Transaksi!]!
    transaksiById(id: ID!): Transaksi
  }
`;

module.exports = typeDefs;
