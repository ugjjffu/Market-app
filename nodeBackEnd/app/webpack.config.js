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
function extractionOfConf(){
  return [
    MiniCssExtractPlugin.loader,
    // "style-loader",
    //style loader is replaced by this MiniCssExtractPlugin
    "css-loader",
  ];
}
module.exports = {
    mode: 'development', // 'production' | 'development' | 'none'
    entry: ['./src/index.js','./test.js'],
    // entry attribute in configuration of webpack determine what file should be contain
    output: {
      //output attribute deterine path of js and its filename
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
        //loader is used to recognize file which cannot be recognized by webpack such as js,css,less,sass,png,jpg and manage them
        {
          test: /\.css$/, // 匹配所有的 css 文件
          use: extractionOfConf(), // 使用 loader 处理 css 文件
          //extract the configuration to a function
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
      //extend function of webpack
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
    //devServer configuration is used to automate deployment
  };
