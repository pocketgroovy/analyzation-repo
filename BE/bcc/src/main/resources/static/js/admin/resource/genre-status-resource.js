(function(){
    'use strict';
 
    var app = angular.module('BijinApp');
    app.factory('genreStatusResource', ['$resource', function($resource) {
        return $resource('/admin/api/genre/status/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/genre/status/:number/:size' },
            updateStatus: {
                method:'PUT',
                url:'/admin/api/genre/status/:id',
                id:'@id',
                params: {
                    status: '@status'
                },
                headers: { 'Content-Type': undefined }
            },
            deleteTag: {
                method:'DELETE',
                url:'/admin/api/genre/:id',
                id:'@id',
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();