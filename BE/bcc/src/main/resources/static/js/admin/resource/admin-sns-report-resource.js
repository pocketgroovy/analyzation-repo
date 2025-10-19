(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('snsReportResource', ['$resource', function($resource) {
        return $resource('/admin/api/sns-report/:id', { id:'@id' }, {
            getPage: {
                method:'POST',
                url:'/admin/api/sns-report/search',
            }

        });
    }]);
})();