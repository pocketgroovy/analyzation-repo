(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.factory('modelRejectResource', ['$resource', function($resource) {
		return $resource('/admin/api/cast/model/reject/:id', { id:'@id' }, {
			getPage: { method:'GET', url:'/admin/api/cast/model/reject/:number/:size' },
				modelReject: {
					method:'PUT',
					url:'/admin/api/cast/model/reject/:id',
					id:'@id',
					headers: { 'Content-Type': undefined }
				}
			}
		);
	}]);
})();

