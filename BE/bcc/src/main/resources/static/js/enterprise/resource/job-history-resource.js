(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobHistoryResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/cast/job/history', { id:'@id' }, {
            getPage: { method:'GET', url:'/enterprise/api/cast/job/history/:userId/:number/:size' },
        });
    }]);
})();
