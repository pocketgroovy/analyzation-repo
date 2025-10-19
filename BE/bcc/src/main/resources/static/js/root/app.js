(function(){
    'use strict';

    // underscore.js モジュール作成
    angular.module('underscore', []).factory('_', function() {
        return _;
    });

    // Growth Cloud メインアプリケーション作成
    angular.module('BijinApp', ['ngResource', 'ngRoute', 'underscore', 'ui.bootstrap', 'ngAnimate', 'ngSanitize','ngStorage', 'ngRateIt','slick','filters']);

    var app = angular.module('BijinApp');

    angular.module('filters', []).filter('zeropad', function() {
        return function(input, n) {
            if(input === undefined)
                input = ""
            if(input.length >= n)
                return input
            var zeros = "0".repeat(n);
            return (zeros + input).slice(-1 * n)
        };
    });

})();