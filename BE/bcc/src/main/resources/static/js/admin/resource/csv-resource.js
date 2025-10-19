(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('csvResource', ['$resource', function($resource) {
        return $resource('/admin/api/csv/', {}, {
            delete: {
                method:'GET',
                url:'/admin/api/csv/delete',
                params: {
                    type: '@type',
                    filename: '@filename'
                },
                headers: { 'Content-Type': undefined }
            },
            castCsv: { method:'GET', url:'/admin/api/cast/dp_csv' }
        });
    }]);
})();