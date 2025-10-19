(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('adminCountResource', ['$resource', function($resource) {
        return $resource('/admin/api/count/:id', { id:'@id' }, {
            getClientCount: { method:'GET', url:'/admin/api/count/client/:month/:year' },
            getCastCount: { method:'GET', url:'/admin/api/count/cast/:month/:year' },
            getAppointmentCount: { method: 'GET', url: '/admin/api/count/appointment/:month/:year' }
        });
    }]);
})();