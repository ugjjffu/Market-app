module.exports = {
    // ...其他配置
    extends: [
      // ...其他扩展
      'plugin:import/errors',
      'plugin:import/warnings',
    ],
    parserOptions: {
      ecmaVersion: 2020, // 或者更高版本
      sourceType: 'module',
      ecmaFeatures: {
        jsx: true, // 如果你使用 JSX
        modules: true, // 启用对 ES6 模块的支持
      },
    },
    rules: {
      // ...其他规则
      // 'import/newline-after-import': 'error', // 例如，导入后必须换行
      // 'import/no-unresolved': 'error', // 无法解析的导入将抛出错误
      // 'import/first': 'error', // 导入必须在文件顶部
      // ...更多 import 相关规则
    },
  };