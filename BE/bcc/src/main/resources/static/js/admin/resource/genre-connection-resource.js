(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('genreConnectionResource', ['$resource', function ($resource) {
        return $resource('admin/api/genre-connection/list',{}, {
            getList: {
                method: 'GET',
                url: '/admin/api/genre-connection/list'
            },
            getDefaultTagId: {
                method: 'GET',
                url: '/admin/api/genre-connection/default-tag-id'
            },
            editTagId: {
                method: 'PUT',
                url: '/admin/api/genre-connection/edit',
                params: {
                    tagId: '@tagId',
                    id: '@id'
                },
                headers: { 'Content-Type': undefined }
            },
            editDefaultTagId: {
                method: 'POST',
                url: '/admin/api/genre-connection/update-default-tag',
                params: {
                    tagId: '@tagId'
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);

})();