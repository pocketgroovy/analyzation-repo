(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('enterpriseAccountResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/production/:id', { id:'@id' }, {
            request: {
                method:'POST',
                url:'/enterprise/api/production/request',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("form", new Blob([angular.toJson(data)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            edit: {
                method:'POST',
                url:'/enterprise/api/production/edit',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("form", new Blob([angular.toJson(data)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            editNotification: {
                method: 'POST',
                url:'/enterprise/api/notification',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("form", new Blob([angular.toJson(data)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            getOrganizerBankAccount: {
                method:'GET',
                url:'/enterprise/api/organizer/bank-account',
                isArray: false
            }
        });
    }]);
})();