(function(){
    'use strict';
 
    var app = angular.module('BijinApp');
    app.factory('clientDeleteResource', ['$resource', function($resource) {
        return $resource('/admin/api/client/delete/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/client/delete/:number/:size' },
            clientDelete: {
                method:'PUT',
                url:'/admin/api/client/delete/:id',
                id:'@id',
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();