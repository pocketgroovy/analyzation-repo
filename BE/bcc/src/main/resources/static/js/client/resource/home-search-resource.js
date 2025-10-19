(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('homeSearchResource', ['$resource', function($resource) {
        return $resource('/client/api/home/search/:id', { id:'@id' }, {
            getPage: {
                method:'POST',
                url:'/client/api/home/search',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("modelSearchParam", new Blob([angular.toJson(data.modelSearchParam)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            getTagCount: {
                method:'GET',
                url:'/client/api/home/search/count'
            }
        });
    }]);
})();