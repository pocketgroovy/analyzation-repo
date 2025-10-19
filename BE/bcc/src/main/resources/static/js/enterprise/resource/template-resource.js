(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('templateResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/template/:templateId', { templateId:'@templateId' }, {
            getList: {
                method:'GET',
                isArray: true,
                url:'/enterprise/api/template/list'
            },
            create: {
                method:'POST',
                url:'/enterprise/api/template/create',
                transformRequest: function (data) {
                    let formData = new FormData();

                    formData.append("form", new Blob([angular.toJson(data)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            edit: {
                method:'POST',
                url:'/enterprise/api/template/edit',
                transformRequest: function (data) {
                    let formData = new FormData();

                    formData.append("form", new Blob([angular.toJson(data)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            delete: {
                method:'POST',
                url:'/enterprise/api/template/delete/:templateId',
                templateId:'@templateId'
            }
        });
    }]);
})();