(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerRejectResource', ['$resource', function($resource) {
        return $resource('/client/api/offer/reject/notification/off', {}, {
            disableNotification: {
                method: 'POST',
                url: '/client/api/offer/reject/notification/off',
                params: {
                    offerId: '@offerId'
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();