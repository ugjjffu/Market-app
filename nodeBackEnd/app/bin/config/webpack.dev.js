// Generated using webpack-cli https://github.com/webpack/webpack-cli

const ESLintWebpackPlugin = require('eslint-webpack-plugin');
const HtmlWebpackPlugin = require('html-webpack-plugin');
const { template } = require('lodash');
const MiniCssExtractPlugin = require('mini-css-extract-plugin');
const { plugin } = require('mongoose');
const path = require('path');
// const HtmlWebpackPlugin = require('html-webpack-plugin');
// const WorkboxWebpackPlugin = require('workbox-webpack-plugin');

// const isProduction = process.env.NODE_ENV == 'production';


// const stylesHandler = 'style-loader';



// const config = {
//     entry: './src/index.js',
//     output: {
//         path: path.resolve(__dirname, 'dist'),
//     },
//     devServer: {
//         open: true,
//         host: 'localhost',
//     },
//     plugins: [
//         new HtmlWebpackPlugin({
//             template: 'index.html',
//         }),

//         // Add your plugins here
//         // Learn more about plugins from https://webpack.js.org/configuration/plugins/
//     ],
//     module: {
//         rules: [
//             {
//                 test: /\.(js|jsx)$/i,
//                 loader: 'babel-loader',
//             },
//             {
//                 test: /\.css$/i,
//                 use: [stylesHandler, 'css-loader', 'postcss-loader'],
//             },
//             {
//                 test: /\.(eot|svg|ttf|woff|woff2|png|jpg|gif)$/i,
//                 type: 'asset',
//             },
//             {
//                 test: /\.js$/,
//                 use: [
//                   {
//                     loader: 'webpack-remote-resources-plugin/loader',
//                     options: {
//                       name: '[contenthash].js',
//                       outputPath: 'remote-js/',
//                       publicPath: 'http://localhost/',
//                     },
//                   },
//                 ],
//             },
//             // Add your rules for custom modules here
//             // Learn more about loaders from https://webpack.js.org/loaders/
//         ],
//     },
// };

module.exports = {
    mode: 'development', // 'production' | 'development' | 'none'
    entry: ['./src/index.js','./test.js'],
    output: {
      filename: 'js/bundle.js', // 输出文件的名称
      path: path.resolve(__dirname, 'dist'), // 输出文件的目录
      clean: true,
    },
    module: {
      rules: [
        // 配置 loader 规则
        {
          test: /\.js$/, // 匹配所有的 js 文件
          exclude: /node_modules/, // 排除 node_modules 文件夹
          use: 'babel-loader', // 使用 babel-loader 处理 js 文件
        },
        {
          test: /\.css$/, // 匹配所有的 css 文件
          use: [
            MiniCssExtractPlugin.loader,
            // "style-loader",
            //style loader is replaced by this MiniCssExtractPlugin
            "css-loader",
          ], // 使用 loader 处理 css 文件
        },
        {
          test: /\.sass$/, // 匹配所有的 css 文件
          use: ["sass-loader"], // 使用 loader 处理 css 文件
        },
        {
          test: /\.(png|jpeg?g|gif|webp|svg)$/, // 匹配所有的 css 文件
          type: "asset",
          parser: {
            dataUrlCondition:{
              maxSize: 10*2400
            }
          }
        }
      ],
    },
    plugins: [
      new ESLintWebpackPlugin({
        context: path.resolve(__dirname,"src"),
      }),
      new HtmlWebpackPlugin({
        template: path.resolve(__dirname,"./index.html"),
      }),
      new MiniCssExtractPlugin({
        // filename:"static/css/main.css"
      }),
      //this plugin will extract all the css inside of bundle.js
    ],
    devServer:{
      host: "localhost",
      port: "3001",
      open: true,
    }
    //自动打包配置,如果html改变会自动编译打包部署
  };
