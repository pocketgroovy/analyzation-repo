(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.filter('nl2br', ['$sce', function ($sce) {
        return function (text) {
            return text ? $sce.trustAsHtml(text.replace(/[\r\n|\r|\n]/g, '<br/>')) : '';
        };
    }]);
})();