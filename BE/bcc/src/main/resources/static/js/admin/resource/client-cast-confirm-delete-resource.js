(function(){
    'use strict';
 
    var app = angular.module('BijinApp');
    app.factory('clientCastConfirmDeleteResource', ['$resource', function($resource) {
        return $resource('/admin/api/client/cast-confirm/delete/:id', { id:'@id' }, {
            castDelete: {
                method:'GET',
                url:'/admin/api/client/cast-confirm/delete/:id'
            }
        });
    }]);
})();