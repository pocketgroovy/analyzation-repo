(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('userMemoResource', ['$resource', function ($resource) {
        return $resource('/usermemo/api/memo/userId', {userId: '@userId'}, {
            save: {
                method: 'POST',
                url: '/usermemo/api/save',
                transformRequest: function (data) {
                    var formData = new FormData();

                    formData.append("userId", new Blob([angular.toJson(data.userId)], {type: "application/json"}));
                    if (data.memo !== null) {
                        formData.append("memo", data.memo);
                    }

                    return formData;
                },
                headers: {'Content-Type': undefined}
            },
            update: {
                method: 'POST',
                url: '/usermemo/api/update',
                transformRequest: function (data) {
                    var formData = new FormData();

                    formData.append("userMemoId", new Blob([angular.toJson(data.userMemoId)], {type: "application/json"}));
                    if (data.memo !== null) {
                        formData.append("memo", data.memo);
                    }

                    return formData;
                },
                headers: {'Content-Type': undefined}
            }
        });
    }]);
})();
