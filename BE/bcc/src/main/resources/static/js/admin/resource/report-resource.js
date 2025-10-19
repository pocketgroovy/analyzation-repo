(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('reportResource', ['$resource', function($resource) {
        return $resource('/admin/api/report/:id', { id:'@id' }, {
            getCastReportPage: { method:'GET', url:'/admin/api/report/cast/:number/:size' },
            getClientReportPage: { method:'GET', url:'/admin/api/report/client/:number/:size' },
            getClientReportList: { method:'GET', url:'/admin/api/report/client/:id' ,isArray : true},
            editCastReport: { method:'POST', url:'/admin/api/report/cast/:id' },
            editClientReport: { method:'POST', url:'/admin/api/report/client/:id' }
        });
    }]);
})();