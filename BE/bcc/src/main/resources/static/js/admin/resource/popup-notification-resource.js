(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('popupNotificationResource', ['$resource', function ($resource) {
        return $resource('/admin/api/popup-notification/:id', { id: '@id' }, {
            getPage:
            {
                method: 'GET',
                url: '/admin/api/popup_notification/:pageNumber/:pageSize'
            },
            getDetail: {
                method: 'GET',
                url: '/admin/api/popup_notification/:id',
                params: {
                    id: '@id'
                },
                contentType: 'application/json'
            },
            updateOrCreate: {
                method:'POST',
                url:'/admin/api/popup_notification',
                transformRequest: function (data) {
                    let formData = new FormData();
                    if(data.image && (typeof(data.image) == "object" || data.image instanceof Object)){
                        formData.append("image",  data.image[0] );
                        delete data.image;
                    }
                    formData.append("form", new Blob([angular.toJson(data)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            delete: {
                method: 'DELETE',
                url: '/admin/api/popup_notification/:id',
                params: {
                    id: '@id'
                }
            }

        });
    }]);
})();
