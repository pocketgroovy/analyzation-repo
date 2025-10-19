(function(){
    'use strict';
 
    var app = angular.module('BijinApp');
    app.factory('clientCastConfirmResource', ['$resource', function($resource) {
        return $resource('/admin/api/client/cast-confirm/:clientId', { clientId:'@clientId' }, {
            getPage: {
                method:'GET',
                url:'/admin/api/client/cast-confirm/:id/:number/:size'
            },
            registerCast: {
                method:'POST',
                url:'/admin/api/client/cast-confirm/register/:clientId',
                clientId:'@clientId',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("profileCodes", data.profileCodes);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();