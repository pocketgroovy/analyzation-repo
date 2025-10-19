(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('violationResource', ['$resource', function($resource) {
        return $resource('/admin/api/violation/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/violation/:number/:size' }
        });
    }]);
})();