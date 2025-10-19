(function(){
    'use strict';

    // underscore.js モジュール作成
    angular.module('underscore', []).factory('_', function() {
        return _;
    });

    // Growth Cloud メインアプリケーション作成
    angular.module('BijinApp', ['ngResource', 'ngRoute', 'ui.bootstrap', 'blockUI', 'ngAnimate', 'ngSanitize', 'ngStorage', 'underscore', 'ja.qr', 'ngRateIt']);

    let app = angular.module('BijinApp');

})();
