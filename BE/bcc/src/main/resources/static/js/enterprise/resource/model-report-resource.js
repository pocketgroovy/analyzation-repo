(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('modelReportResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/cast/report', { id:'@id' }, {
            getReport: {
                method:'GET',
                url:'/enterprise/api/cast/report-detail',
                params: {
                    id: '@id'
                }
            }
        });
    }]);
})();
