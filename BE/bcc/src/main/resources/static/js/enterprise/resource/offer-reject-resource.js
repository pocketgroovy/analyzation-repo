(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerRejectResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/offer/reject/notification/off', {}, {
            disableNotification: {
                method: 'POST',
                url: '/enterprise/api/offer/reject/notification/off',
                params: {
                    offerId: '@offerId'
                },
                headers: { 'Content-Type': undefined }
            },
            addReject: {
                method: 'POST',
                url: '/enterprise/api/offer/reject',
                headers: {'Content-Type': undefined},
                params:{
                    castId: '@castId'
                },
                transformRequest: function (data) {
                    var formData = new FormData();
                    var editData = angular.copy(data.form);
                    formData.append("form", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    return formData;
                }
            }
        });
    }]);
})();