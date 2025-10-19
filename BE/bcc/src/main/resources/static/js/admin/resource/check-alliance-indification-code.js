(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('checkAllianceIndificationCodeResource', ['$resource', function($resource) {
        return $resource('/admin/api/client/check-alliance-indification-code', {}, {
            checkExist: {
                method: 'GET',
                url: '/admin/api/client/check-alliance-indification-code',
                params: {
                    userId: '@userId',
                    allianceIndificationCode: '@allianceIndificationCode'
                },
                headers: { 'Content-Type': "application/json" }
            }
        });
    }]);
})();