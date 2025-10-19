(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('memoResource', ['$resource', function($resource) {
        return $resource('/subscriber/api/memo/:id', { id:'@id' }, {
            getList: {
                method:'GET',
                isArray:true,
                url:'/subscriber/api/list-memo/:id',
                id:'@id'
            },
            add: {
                method:'POST',
                url:'/subscriber/api/memo/register',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("memo", new Blob([angular.toJson(data.candidateMemo)], {type: "application/json"}));
                    formData.append("_csrf", data.csrf);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            edit: {
                method:'POST',
                url:'/subscriber/api/memo/edit/:id',
                id:'@id',
                transformRequest: function (data) {
                    var formData = new FormData();
                    var type = "application/json";
                    formData.append("memo", new Blob([angular.toJson(data.candidateMemo)], {type: type}));
                    formData.append("_csrf", data.csrf);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            deleteMemo: {
                method:'GET',
                url:'/subscriber/api/memo/deleteMemo/:id',
                id:'@id'
            }

        });
    }]);
})();