(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('myNumberResource', ['$resource', function($resource) {
        return $resource('/admin/api/agency/:id', { id:'@id' }, {
            delete: { method: 'DELETE', url: '/admin/api/my_number/:id'},
            getPage: { method:'GET', url:'/admin/api/my_number/:number/:size' }
        });
    }]);
})();