module.exports = {
  devServer: {
    port: 8081,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        ws: false,
        secure: false,
        // 如需重写路径可启用： pathRewrite: { '^/api': '/api' }
      },
    },
  },
};