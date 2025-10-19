(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('openProviderResource', ['$resource', function($resource) {
        return $resource('/oidc/api/unlink', {}, {
            unlink: {
                method: 'POST',
                isArray:false,
                url:'/oidc/api/unlink',
                timeout: 60000,
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("userId", data.userId);
                    formData.append("systemId", data.systemId);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            link : {
                method: 'POST',
                isArray:false,
                timeout: 60000,
                url:'/oidc/api/link/available-cast',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("userId", data.userId);
                    formData.append("systemId", data.systemId);
                    formData.append("uidHashed", data.uidHashed);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            disagreeTerms : {
                method: 'POST',
                isArray:false,
                timeout: 60000,
                url:'/oidc/api/terms/disagree',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("userId", data.userId);
                    formData.append("uidHashed", data.uidHashed);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            uploadData: {
                method:'POST',
                isArray:false,
                timeout: 60000,
                url:'/oidc/api/save/connect',
                transformRequest: function (data) {
                    var formData = new FormData();
                    // formData.append("_csrf", data.csrf);
                    formData.append("sysId",new Blob([angular.toJson(data.id)], {type: "application/json"}));
                    formData.append("data", new Blob([angular.toJson(data.oAuth2User)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();