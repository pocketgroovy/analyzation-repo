(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.factory('summaryResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/summary/:id', { id: '@id' }, {
            cast: {
                method: 'GET',
                url: '/enterprise/api/summary/cast',
                isArray: false,
                params: {
                    showDate: '@showDate'
                }
            },
            chartYear: {
                method: 'GET',
                url: '/enterprise/api/summary/year',
                isArray: true
            },
            client: {
                method: 'GET',
                url: '/enterprise/api/summary/client',
                isArray: false,
                params: {
                    showDate: '@showDate'
                }
            }
        });
    }]);
})();