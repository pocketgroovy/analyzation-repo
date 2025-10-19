(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('adminCastDetailResource', ['$resource', function ($resource) {
        return $resource('/admin/api/cast-detail/:id', {id: '@id'}, {
            getPage: {method: 'GET', url: '/admin/api/cast-detail/:number/:size'},
        });
    }]);
})();