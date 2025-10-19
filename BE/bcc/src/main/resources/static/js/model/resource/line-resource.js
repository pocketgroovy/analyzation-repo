(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('lineResource', ['$resource', function($resource) {
        return $resource('/cast/api/line/:id', { id:'@id' }, {
            deleteLine: {
                method: 'POST',
                url:'/cast/api/line/delete',
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("snsLine", new Blob([angular.toJson(data)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();