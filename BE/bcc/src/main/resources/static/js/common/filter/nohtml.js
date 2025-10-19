(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.filter('nohtml', [function () {
        return function (text) {
            return text ? text.replace(/&/g, '&amp;').replace(/"/g, '&quot;').replace(/</g, '&lt;').replace(/>/g, '&gt;') : '';
        };
    }]);
})();