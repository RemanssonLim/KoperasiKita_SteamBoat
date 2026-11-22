const { QueryTypes } = require("sequelize");
const sequelize = require("../../config/database");

const resolvers = {
  Query: {
    transaksi: async () => {
      const rows = await sequelize.query(
        "SELECT id, ukm_name, type, amount, notes, upload_file, created_by, transaction_date, created_at, updated_at FROM ukm_transactions WHERE deleted_at IS NULL ORDER BY id DESC",
        { type: QueryTypes.SELECT }
      );
      return rows;
    },

    transaksiById: async (_, { id }) => {
      const rows = await sequelize.query(
        "SELECT id, ukm_name, type, amount, notes, upload_file, created_by, transaction_date, created_at, updated_at FROM ukm_transactions WHERE id = :id AND deleted_at IS NULL LIMIT 1",
        {
          replacements: { id },
          type: QueryTypes.SELECT,
        }
      );
      return rows[0] || null;
    },
  },
};

module.exports = resolvers;
